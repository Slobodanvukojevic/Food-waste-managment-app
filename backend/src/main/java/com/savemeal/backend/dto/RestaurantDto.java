package com.savemeal.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDto {
    private Long id;
    private String name;
    private String description;
    private String address;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private Double rating;
    private String category;
    private Double distance; // Set dynamically when doing spatial queries
}
