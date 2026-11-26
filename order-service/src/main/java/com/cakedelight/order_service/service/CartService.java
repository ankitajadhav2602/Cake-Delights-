
package com.cakedelight.order_service.service;

import com.cakedelight.order_service.entity.CartItem;
import com.cakedelight.order_service.repository.CartItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartService {

    private final CartItemRepository cartRepository;

    public CartService(CartItemRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Transactional
    public CartItem addToCart(CartItem item) {

        if (item.getCustomerId() == null ||
                item.getCakeId() == null) {
            throw new IllegalArgumentException(
                    "Customer ID and Cake ID are required");
        }

        if (item.getQuantity() == null ||
                item.getQuantity() < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        return cartRepository
                .findByCustomerIdAndCakeId(
                        item.getCustomerId(),
                        item.getCakeId()
                )
                .map(existing -> {
                    existing.setQuantity(
                            existing.getQuantity() + item.getQuantity()
                    );
                    return cartRepository.save(existing);
                })
                .orElseGet(() -> {
                    item.setId(null);
                    return cartRepository.save(item);
                });
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId);
    }

    @Transactional
    public CartItem updateQuantity(
            Long customerId,
            Long itemId,
            Integer quantity) {

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        CartItem item = findCustomerItem(customerId, itemId);

        item.setQuantity(quantity);

        return cartRepository.save(item);
    }

    @Transactional
    public void removeFromCart(
            Long customerId,
            Long itemId) {

        CartItem item = findCustomerItem(customerId, itemId);

        cartRepository.delete(item);
    }


    private CartItem findCustomerItem(
            Long customerId,
            Long itemId) {

        CartItem item = cartRepository.findById(itemId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Cart item not found: " + itemId)
                );

        if (!item.getCustomerId().equals(customerId)) {
            throw new NoSuchElementException(
                    "Cart item not found for customer: "
                            + customerId);
        }

        return item;
    }
}
