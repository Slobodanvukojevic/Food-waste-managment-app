package com.savemeal.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "surprise_bags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurpriseBag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private String name; // e.g. "Mix Bakery Bag"

    private String description;

    @Column(nullable = false)
    private Double originalPrice;

    @Column(nullable = false)
    private Double discountedPrice;

    @Column(nullable = false)
    private Integer quantityAvailable;

    private LocalDateTime pickupStartTime;
    private LocalDateTime pickupEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BagStatus status;

    public enum BagStatus {
        AVAILABLE,
        SOLD_OUT,
        INACTIVE
    }
}
