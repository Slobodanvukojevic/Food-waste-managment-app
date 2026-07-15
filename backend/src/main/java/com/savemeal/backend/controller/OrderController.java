package com.savemeal.backend.controller;

import com.savemeal.backend.dto.OrderDto;
import com.savemeal.backend.model.Order;
import com.savemeal.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    /**
     * Book/Reserve a surprise bag in real-time.
     */
    @PostMapping("/book")
    public ResponseEntity<OrderDto> bookBag(
            @RequestParam("userId") Long userId,
            @RequestParam("bagId") Long bagId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        return new ResponseEntity<>(orderService.bookBag(userId, bagId, quantity), HttpStatus.CREATED);
    }

    /**
     * Get booking history for a specific customer.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDto>> getOrdersByUser(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    /**
     * Update order status (e.g. Ready, Completed, Cancelled).
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") String status) {
        Order.OrderStatus targetStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(orderService.updateStatus(id, targetStatus));
    }

    /**
     * Validate verification pickup code (typically scanned or typed by partner).
     * Submits pick-up execution.
     */
    @PostMapping("/validate-pickup")
    public ResponseEntity<OrderDto> validatePickup(@RequestParam("pickupCode") String pickupCode) {
        return ResponseEntity.ok(orderService.validateAndPickup(pickupCode));
    }
}
