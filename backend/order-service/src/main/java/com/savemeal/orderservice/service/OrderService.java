package com.savemeal.orderservice.service;

import com.savemeal.orderservice.client.RestaurantClient;
import com.savemeal.orderservice.client.UserClient;
import com.savemeal.orderservice.client.dto.SurpriseBagDto;
import com.savemeal.orderservice.client.dto.UserDto;
import com.savemeal.orderservice.dto.OrderDto;
import com.savemeal.orderservice.exception.InsufficientInventoryException;
import com.savemeal.orderservice.exception.ResourceNotFoundException;
import com.savemeal.orderservice.model.Order;
import com.savemeal.orderservice.model.OrderStatusHistory;
import com.savemeal.orderservice.model.Promocode;
import com.savemeal.orderservice.repository.OrderRepository;
import com.savemeal.orderservice.repository.OrderStatusHistoryRepository;
import com.savemeal.orderservice.repository.PromocodeRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final PromocodeRepository promocodeRepository;

    private final UserClient userClient;
    private final RestaurantClient restaurantClient;

    private final SecureRandom secureRandom = new SecureRandom();

    @PostConstruct
    public void seedPromocodes() {
        if (promocodeRepository.count() == 0) {
            log.info("Seeding default promocode 'WELCOMESM' (150 RSD discount)...");
            Promocode promo = Promocode.builder()
                    .code("WELCOMESM")
                    .discountAmount(150.0)
                    .expirationDate(LocalDateTime.now().plusYears(1))
                    .active(true)
                    .build();
            promocodeRepository.save(promo);
        }
    }

    @Transactional
    public OrderDto bookBag(Long userId, Long bagId, Integer quantity, String promoCode) {
        log.info("Creating reservation - User: {}, Bag: {}, Qty: {}, Promo: {}", userId, bagId, quantity, promoCode);

        // 1. Validate User via Feign
        UserDto userDto;
        try {
            userDto = userClient.getUserById(userId);
        } catch (Exception e) {
            throw new ResourceNotFoundException("User validation failed. User does not exist with ID: " + userId);
        }

        // 2. Fetch Bag details via Feign
        SurpriseBagDto bagDto;
        try {
            bagDto = restaurantClient.getBagById(bagId);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Surprise Bag does not exist with ID: " + bagId);
        }

        // 3. Check stock
        if (!"AVAILABLE".equals(bagDto.getStatus()) || bagDto.getQuantityAvailable() < quantity) {
            throw new InsufficientInventoryException("Not enough packages available. Requested: " + quantity);
        }

        // 4. Update Stock via Feign REST call
        try {
            restaurantClient.decreaseStock(bagId, quantity);
        } catch (Exception e) {
            throw new InsufficientInventoryException("Failed to lock stock for Surprise Bag. Please try again.");
        }

        // 5. Calculate Price and Promo Discount
        double priceWithoutPromo = bagDto.getDiscountedPrice() * quantity;
        double discount = 0.0;
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            Optional<Promocode> promoOpt = promocodeRepository.findByCodeIgnoreCaseAndActiveTrue(promoCode.trim());
            if (promoOpt.isPresent()) {
                Promocode promo = promoOpt.get();
                if (promo.getExpirationDate().isAfter(LocalDateTime.now())) {
                    discount = promo.getDiscountAmount();
                    log.info("Applying Promo Discount: {} RSD", discount);
                }
            }
        }
        double totalPrice = Math.max(0.0, priceWithoutPromo - discount);

        // 6. Save Order
        String pickupCode = generatePickupCode();
        Order order = Order.builder()
                .userId(userId)
                .surpriseBagId(bagId)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .status(Order.OrderStatus.PENDING)
                .reservationTime(LocalDateTime.now())
                .pickupCode(pickupCode)
                .build();

        Order saved = orderRepository.save(order);

        // 7. Write Audit Trail History
        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(saved.getId())
                .status(Order.OrderStatus.PENDING)
                .statusChangeTime(LocalDateTime.now())
                .comment("Inicijalno rezervisano preko API Gateway-a.")
                .build();
        orderStatusHistoryRepository.save(history);

        log.info("Created Order ID: {} with Pickup Code: {}", saved.getId(), pickupCode);
        return mapToDto(saved, userDto, bagDto);
    }

    public List<OrderDto> getOrdersByUser(Long userId) {
        UserDto userDto = null;
        try {
            userDto = userClient.getUserById(userId);
        } catch (Exception e) {
            // Gracefully continue without user metadata if offline
        }
        
        final UserDto finalUser = userDto;
        return orderRepository.findByUserIdOrderByReservationTimeDesc(userId)
                .stream()
                .map(order -> {
                    SurpriseBagDto bagDto = null;
                    try {
                        bagDto = restaurantClient.getBagById(order.getSurpriseBagId());
                    } catch (Exception e) {
                        // Ignore
                    }
                    return mapToDto(order, finalUser, bagDto);
                })
                .collect(Collectors.toList());
    }

    public OrderDto getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        UserDto userDto = null;
        try { userDto = userClient.getUserById(order.getUserId()); } catch (Exception e) {}

        SurpriseBagDto bagDto = null;
        try { bagDto = restaurantClient.getBagById(order.getSurpriseBagId()); } catch (Exception e) {}

        return mapToDto(order, userDto, bagDto);
    }

    @Transactional
    public OrderDto updateStatus(Long id, Order.OrderStatus targetStatus) {
        log.info("Updating order ID: {} to status: {}", id, targetStatus);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        order.setStatus(targetStatus);
        if (targetStatus == Order.OrderStatus.COMPLETED) {
            order.setPickupTime(LocalDateTime.now());
        }
        Order saved = orderRepository.save(order);

        // Update Audit History
        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(saved.getId())
                .status(targetStatus)
                .statusChangeTime(LocalDateTime.now())
                .comment("Status ažuriran na: " + targetStatus)
                .build();
        orderStatusHistoryRepository.save(history);

        return getById(saved.getId());
    }

    @Transactional
    public OrderDto validateAndPickup(String pickupCode) {
        log.info("Validating pickup code: {}", pickupCode);
        Order order = orderRepository.findByPickupCode(pickupCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with pickup code: " + pickupCode));

        if (order.getStatus() == Order.OrderStatus.COMPLETED) {
            throw new IllegalStateException("Order has already been completed/picked up.");
        }
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order has been cancelled.");
        }

        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setPickupTime(LocalDateTime.now());
        orderRepository.save(order);

        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(order.getId())
                .status(Order.OrderStatus.COMPLETED)
                .statusChangeTime(LocalDateTime.now())
                .comment("Uspešno verifikovan pickup kod. Rezervacija završena.")
                .build();
        orderStatusHistoryRepository.save(history);

        return getById(order.getId());
    }

    private String generatePickupCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("SM-");
        for (int i = 0; i < 4; i++) {
            sb.append(chars.charAt(secureRandom.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private OrderDto mapToDto(Order order, UserDto user, SurpriseBagDto bag) {
        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .userEmail(user != null ? user.getEmail() : "N/A")
                .surpriseBagId(order.getSurpriseBagId())
                .surpriseBagName(bag != null ? bag.getName() : "N/A")
                .restaurantId(bag != null ? bag.getRestaurantId() : null)
                .restaurantName(bag != null ? bag.getRestaurantName() : "N/A")
                .restaurantAddress("N/A")
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus().name())
                .reservationTime(order.getReservationTime())
                .pickupTime(order.getPickupTime())
                .pickupCode(order.getPickupCode())
                .build();
    }
}
