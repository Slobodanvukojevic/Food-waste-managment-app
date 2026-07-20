package com.savemeal.orderservice.repository;

import com.savemeal.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByReservationTimeDesc(Long userId);
    Optional<Order> findByPickupCode(String pickupCode);
}
