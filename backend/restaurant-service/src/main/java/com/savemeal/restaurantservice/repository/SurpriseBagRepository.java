package com.savemeal.restaurantservice.repository;

import com.savemeal.restaurantservice.model.SurpriseBag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurpriseBagRepository extends JpaRepository<SurpriseBag, Long> {
    List<SurpriseBag> findByRestaurantIdAndStatus(Long restaurantId, SurpriseBag.BagStatus status);
}
