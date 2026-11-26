
package com.cakedelight.notification.service;

import com.cakedelight.notification.entity.Notification;
import com.cakedelight.notification.repository.NotificationRepository;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OrderEventListener {

    private final NotificationRepository notificationRepository;

    public OrderEventListener(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @RabbitListener(
            queuesToDeclare = @Queue(
                    value = "cake.order.queue",
                    durable = "true"
            )
    )
    public void receiveMessage(String message) {

        System.out.println("================================");
        System.out.println("CAKE DELIGHT NOTIFICATION");
        System.out.println(message);
        System.out.println("================================");

        Matcher orderMatcher = Pattern.compile(
                "Order ID:\\s*(\\d+)"
        ).matcher(message);

        Matcher customerMatcher = Pattern.compile(
                "Customer ID:\\s*(\\d+)"
        ).matcher(message);

        if (!orderMatcher.find() || !customerMatcher.find()) {
            throw new IllegalArgumentException(
                    "Invalid order notification message"
            );
        }

        Long orderId = Long.valueOf(orderMatcher.group(1));
        Long customerId = Long.valueOf(customerMatcher.group(1));

        Notification notification = new Notification();

        notification.setOrderId(orderId);
        notification.setCustomerId(customerId);
        notification.setMessage(message);

        notificationRepository.save(notification);

        System.out.println(
                "Notification saved successfully for Customer ID: "
                        + customerId
        );
    }
}
