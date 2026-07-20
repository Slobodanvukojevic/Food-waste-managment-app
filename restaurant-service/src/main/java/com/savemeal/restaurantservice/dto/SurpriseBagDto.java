package com.savemeal.restaurantservice.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
