
package com.cakedelight.order_service.controller;

import com.cakedelight.order_service.entity.CartItem;
import com.cakedelight.order_service.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(
            @Valid @RequestBody CartItem item) {

        CartItem savedItem = cartService.addToCart(item);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Item successfully added to cart.");
        response.put("data", savedItem);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<Map<String, Object>> getCart(
            @PathVariable Long customerId) {

        List<CartItem> cartItems = cartService.getCart(customerId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Cart items retrieved successfully.");
        response.put("data", cartItems);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable Long customerId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {

        CartItem updatedItem = cartService.updateQuantity(
                customerId, itemId, quantity);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Cart item quantity updated successfully.");
        response.put("data", updatedItem);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Long customerId,
            @PathVariable Long itemId) {

        cartService.removeFromCart(customerId, itemId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Item successfully removed from cart.");

        return ResponseEntity.ok(response);
    }
}
