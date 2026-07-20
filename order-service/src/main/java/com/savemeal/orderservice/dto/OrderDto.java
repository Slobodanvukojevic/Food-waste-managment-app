package com.savemeal.orderservice.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private Long userId;
    private String userEmail;
    private Long surpriseBagId;
    private String surpriseBagName;
    private Long restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private Integer quantity;
    private Double totalPrice;
    private String status;
    private LocalDateTime reservationTime;
    private LocalDateTime pickupTime;
    private String pickupCode;
}
