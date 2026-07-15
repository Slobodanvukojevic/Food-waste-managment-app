package com.savemeal.orderservice.client.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SurpriseBagDto {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private String name;
    private String description;
    private Double originalPrice;
    private Double discountedPrice;
    private Integer quantityAvailable;
    private LocalDateTime pickupStartTime;
    private LocalDateTime pickupEndTime;
    private String status;
}
