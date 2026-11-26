
package com.cakedelight.order_service.service;

import com.cakedelight.order_service.dto.CakeResponse;
import com.cakedelight.order_service.entity.CakeOrder;
import com.cakedelight.order_service.entity.CartItem;
import com.cakedelight.order_service.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final RestTemplate restTemplate;
    private final OrderEventPublisher orderEventPublisher;

    @Value("${catalog.service.url}")
    private String catalogUrl;

    public OrderService(
            OrderRepository orderRepository,
            CartService cartService,
            RestTemplate restTemplate,
            OrderEventPublisher orderEventPublisher) {

        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.restTemplate = restTemplate;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public CakeOrder checkout(Long customerId) {

        List<CartItem> cartItems =
                cartService.getCart(customerId);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        StringBuilder orderDetails = new StringBuilder();

        for (CartItem item : cartItems) {

            CakeResponse cake = restTemplate.getForObject(
                    catalogUrl + "/api/cakes/" + item.getCakeId(),
                    CakeResponse.class
            );

            if (cake == null) {
                throw new NoSuchElementException(
                        "Cake not found: " + item.getCakeId()
                );
            }

            if (!Boolean.TRUE.equals(cake.getAvailable())) {
                throw new IllegalArgumentException(
                        "Cake is not available: " + cake.getName()
                );
            }

            BigDecimal subtotal = cake.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            totalAmount = totalAmount.add(subtotal);

            orderDetails.append("Cake: ")
                    .append(cake.getName())
                    .append(", Quantity: ")
                    .append(item.getQuantity())
                    .append("\n");
        }

        CakeOrder order = new CakeOrder();

        order.setCustomerId(customerId);
        order.setTotalAmount(totalAmount);
        order.setOrderDetails(orderDetails.toString());
        order.setStatus(CakeOrder.OrderStatus.PLACED);

        CakeOrder savedOrder = orderRepository.save(order);


        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {

                        try {
                            String message =
                                    "Order placed successfully! " +
                                            "Order ID: " + savedOrder.getId() +
                                            ", Customer ID: " + savedOrder.getCustomerId() +
                                            ", Total Amount: " + savedOrder.getTotalAmount();

                            orderEventPublisher.sendMessage(message);

                        } catch (Exception e) {
                            System.err.println(
                                    "RabbitMQ notification failed: "
                                            + e.getMessage()
                            );
                        }
                    }
                }
        );

        return savedOrder;
    }

    @Transactional
    public CakeOrder updateOrderStatus(
            Long orderId,
            CakeOrder.OrderStatus newStatus) {

        CakeOrder order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Order not found: " + orderId
                        )
                );

        CakeOrder.OrderStatus currentStatus = order.getStatus();

        if (currentStatus == null) {
            currentStatus = CakeOrder.OrderStatus.PLACED;
        }

        boolean validTransition = switch (currentStatus) {
            case PLACED ->
                    newStatus == CakeOrder.OrderStatus.PREPARING;
            case PREPARING ->
                    newStatus == CakeOrder.OrderStatus.READY;
            case READY ->
                    newStatus == CakeOrder.OrderStatus.COMPLETED;
            case COMPLETED -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
}
