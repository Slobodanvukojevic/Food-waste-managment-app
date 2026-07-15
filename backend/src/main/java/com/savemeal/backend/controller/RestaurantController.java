package com.savemeal.backend.controller;

import com.savemeal.backend.dto.RestaurantDto;
import com.savemeal.backend.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAll());
    }

    /**
     * ADVANCED SEARCH ON GEOLOCATION
     * URL Example: /api/restaurants/nearby?lat=44.7866&lng=20.4489&radius=5.0
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<RestaurantDto>> getNearbyRestaurants(
            @RequestParam("lat") Double lat,
            @RequestParam("lng") Double lng,
            @RequestParam(value = "radius", defaultValue = "5.0") Double radius) {
        return ResponseEntity.ok(restaurantService.findNearby(lat, lng, radius));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDto> getRestaurantById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(restaurantService.getById(id));
    }
}
