
package com.cakedelight.order_service.controller;

import com.cakedelight.order_service.entity.CakeOrder;
import com.cakedelight.order_service.service.OrderService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout/{customerId}")
    public ResponseEntity<Map<String, Object>> checkout(
            @PathVariable Long customerId) {

        CakeOrder order = orderService.checkout(customerId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Order placed successfully.");
        response.put("data", order);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam CakeOrder.OrderStatus status) {

        CakeOrder updatedOrder = orderService.updateOrderStatus(
                orderId, status);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Order status updated successfully.");
        response.put("data", updatedOrder);

        return ResponseEntity.ok(response);
    }
}
