package com.savemeal.backend.service;

import com.savemeal.backend.dto.RestaurantDto;
import com.savemeal.backend.exception.ResourceNotFoundException;
import com.savemeal.backend.model.Restaurant;
import com.savemeal.backend.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);
    private final RestaurantRepository restaurantRepository;

    /**
     * Finds nearby restaurants within radius using database-level spatial logic.
     * Maps rows to RestaurantDto and appends distance dynamically.
     */
    public List<RestaurantDto> findNearby(Double userLat, Double userLng, Double radiusKm) {
        log.info("Querying restaurants near coordinate [{}, {}] within radius: {} km", userLat, userLng, radiusKm);
        
        List<Object[]> rawResults = restaurantRepository.findNearbyRestaurants(userLat, userLng, radiusKm);
        
        return rawResults.stream().map(row -> {
            Restaurant restaurant = (Restaurant) row[0];
            Double calculatedDistance = (Double) row[1];
            
            return mapToDto(restaurant, calculatedDistance);
        }).collect(Collectors.toList());
    }

    public List<RestaurantDto> getAll() {
        return restaurantRepository.findAll().stream()
                .map(r -> mapToDto(r, null))
                .collect(Collectors.toList());
    }

    public RestaurantDto getById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return mapToDto(restaurant, null);
    }

    private RestaurantDto mapToDto(Restaurant r, Double distance) {
        return RestaurantDto.builder()
                .id(r.getId())
                .name(r.getName())
                .description(r.getDescription())
                .address(r.getAddress())
                .imageUrl(r.getImageUrl())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .rating(r.getRating())
                .category(r.getCategory())
                .distance(distance)
                .build();
    }
}
