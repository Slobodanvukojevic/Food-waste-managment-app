package com.savemeal.restaurantservice.repository;

import com.savemeal.restaurantservice.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    @Query(value = """
        SELECT r, 
        (6371 * acos(cos(radians(:userLat)) * cos(radians(r.latitude)) * cos(radians(r.longitude) - radians(:userLng)) + sin(radians(:userLat)) * sin(radians(r.latitude)))) AS distance 
        FROM Restaurant r 
        WHERE (6371 * acos(cos(radians(:userLat)) * cos(radians(r.latitude)) * cos(radians(r.longitude) - radians(:userLng)) + sin(radians(:userLat)) * sin(radians(r.latitude)))) <= :radius 
        ORDER BY distance ASC
    """)
    List<Object[]> findNearbyRestaurants(
        @Param("userLat") Double userLat, 
        @Param("userLng") Double userLng, 
        @Param("radius") Double radius
    );

    List<Restaurant> findByCategoryIgnoreCase(String category);
}
