package com.savemeal.orderservice.controller;

import com.savemeal.orderservice.dto.OrderDto;
import com.savemeal.orderservice.model.Order;
import com.savemeal.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto> bookBag(
            @RequestParam Long userId,
            @RequestParam Long surpriseBagId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false) String promoCode) {
        return ResponseEntity.ok(orderService.bookBag(userId, surpriseBagId, quantity, promoCode));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDto>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(
            @PathVariable Long id,
            @RequestParam Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @PostMapping("/pickup")
    public ResponseEntity<OrderDto> validateAndPickup(@RequestParam String pickupCode) {
        return ResponseEntity.ok(orderService.validateAndPickup(pickupCode));
    }
}
