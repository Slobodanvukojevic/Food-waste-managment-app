package com.savemeal.backend.service;

import com.savemeal.backend.dto.OrderDto;
import com.savemeal.backend.exception.InsufficientInventoryException;
import com.savemeal.backend.exception.ResourceNotFoundException;
import com.savemeal.backend.model.Order;
import com.savemeal.backend.model.SurpriseBag;
import com.savemeal.backend.model.User;
import com.savemeal.backend.repository.OrderRepository;
import com.savemeal.backend.repository.SurpriseBagRepository;
import com.savemeal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final SurpriseBagRepository surpriseBagRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public OrderDto bookBag(Long userId, Long bagId, Integer quantity) {
        log.info("Processing reservation - User ID: {} wants to reserve {} of Surprise Bag ID: {}", userId, quantity, bagId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // OPTIMISTIC/PESSIMISTIC locking could be added here for highly contested resources.
        // For standard Spring transactional safety, we retrieve and check stock.
        SurpriseBag bag = surpriseBagRepository.findById(bagId)
                .orElseThrow(() -> new ResourceNotFoundException("Surprise Bag not found with id: " + bagId));

        if (bag.getStatus() != SurpriseBag.BagStatus.AVAILABLE || bag.getQuantityAvailable() < quantity) {
            log.warn("Reservation failed - Insufficient inventory for Surprise Bag: {}. Available: {}, Requested: {}", 
                    bag.getName(), bag.getQuantityAvailable(), quantity);
            throw new InsufficientInventoryException("Not enough packages available for booking. Requested: " + quantity);
        }

        // Subtract quantity atomically
        int updatedQuantity = bag.getQuantityAvailable() - quantity;
        bag.setQuantityAvailable(updatedQuantity);
        if (updatedQuantity == 0) {
            bag.setStatus(SurpriseBag.BagStatus.SOLD_OUT);
            log.info("Surprise Bag ID: {} is now sold out", bagId);
        }
        surpriseBagRepository.save(bag);

        // Generate custom secure pickup code (e.g. SM-194A)
        String pickupCode = generatePickupCode();

        double totalPrice = bag.getDiscountedPrice() * quantity;

        Order order = Order.builder()
                .user(user)
                .surpriseBag(bag)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .status(Order.OrderStatus.PENDING)
                .reservationTime(LocalDateTime.now())
                .pickupCode(pickupCode)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Successfully booked package. Created Order ID: {} with Pickup Code: {}", savedOrder.getId(), pickupCode);

        return mapToDto(savedOrder);
    }

    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByReservationTimeDesc(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public OrderDto getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return mapToDto(order);
    }

    @Transactional
    public OrderDto updateStatus(Long id, Order.OrderStatus targetStatus) {
        log.info("Updating order status. Order ID: {} to status: {}", id, targetStatus);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        order.setStatus(targetStatus);
        if (targetStatus == Order.OrderStatus.COMPLETED) {
            order.setPickupTime(LocalDateTime.now());
        }

        Order saved = orderRepository.save(order);
        log.info("Successfully updated Order ID: {} to status: {}", id, targetStatus);
        return mapToDto(saved);
    }

    @Transactional
    public OrderDto validateAndPickup(String pickupCode) {
        log.info("Attempting to validate pickup for code: {}", pickupCode);
        
        Order order = orderRepository.findByPickupCode(pickupCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("No order found with pickup code: " + pickupCode));

        if (order.getStatus() == Order.OrderStatus.COMPLETED) {
            throw new IllegalStateException("Order has already been picked up");
        }
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order was previously cancelled");
        }

        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setPickupTime(LocalDateTime.now());
        orderRepository.save(order);

        log.info("Pickup validation successful. Order ID: {} is now COMPLETED", order.getId());
        return mapToDto(order);
    }

    private String generatePickupCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("SM-");
        for (int i = 0; i < 4; i++) {
            sb.append(chars.charAt(secureRandom.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private OrderDto mapToDto(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .surpriseBagId(order.getSurpriseBag().getId())
                .surpriseBagName(order.getSurpriseBag().getName())
                .restaurantId(order.getSurpriseBag().getRestaurant().getId())
                .restaurantName(order.getSurpriseBag().getRestaurant().getName())
                .restaurantAddress(order.getSurpriseBag().getRestaurant().getAddress())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus().name())
                .reservationTime(order.getReservationTime())
                .pickupTime(order.getPickupTime())
                .pickupCode(order.getPickupCode())
                .build();
    }
}
