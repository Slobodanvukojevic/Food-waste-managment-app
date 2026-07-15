package com.savemeal.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "surprise_bag_id", nullable = false)
    private SurpriseBag surpriseBag;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private LocalDateTime reservationTime;
    private LocalDateTime pickupTime;

    @Column(nullable = false, length = 6)
    private String pickupCode; // Secure 6-character code for validation on pickup

    public enum OrderStatus {
        PENDING,       // Reserved but waiting for confirmation / pickup window
        CONFIRMED,     // Confirmed booking
        READY,         // Ready for pickup
        COMPLETED,     // Safely picked up by the user
        CANCELLED      // Cancelled by user or expired
    }
}
