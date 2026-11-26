
package com.cakedelight.notification.controller;

import com.cakedelight.notification.entity.Notification;
import com.cakedelight.notification.repository.NotificationRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/customer/{customerId}")
    public List<Notification> getCustomerNotifications(
            @PathVariable Long customerId) {

        return notificationRepository.findByCustomerId(customerId);
    }
}
