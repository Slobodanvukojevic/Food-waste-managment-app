package com.savemeal.restaurantservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "restaurant_reviews")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long restaurantId;

    @Column(nullable = false)
    private Long userId;

    private String userName;
    private Double rating;
    private String comment;
}
