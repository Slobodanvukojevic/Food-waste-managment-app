package com.savemeal.restaurantservice.service;

import com.savemeal.restaurantservice.dto.RestaurantDto;
import com.savemeal.restaurantservice.exception.ResourceNotFoundException;
import com.savemeal.restaurantservice.model.Restaurant;
import com.savemeal.restaurantservice.model.SurpriseBag;
import com.savemeal.restaurantservice.repository.RestaurantRepository;
import com.savemeal.restaurantservice.repository.SurpriseBagRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);
    private final RestaurantRepository restaurantRepository;
    private final SurpriseBagRepository surpriseBagRepository;

    @PostConstruct
    public void seedDatabase() {
        if (restaurantRepository.count() == 0) {
            log.info("Seeding restaurant-service database with default Novi Sad listings...");

            Restaurant r1 = Restaurant.builder()
                    .name("Pekara Evropa")
                    .description("Sveža peciva i lisnato testo po tradicionalnoj recepturi.")
                    .address("Bulevar Oslobođenja 62, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400")
                    .latitude(45.2532)
                    .longitude(19.8315)
                    .rating(4.7)
                    .category("BAKERY")
                    .build();

            Restaurant r2 = Restaurant.builder()
                    .name("Index Maja")
                    .description("Legendarni novosadski indeksi sa bogatim prilozima.")
                    .address("Futoška 12, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1542838132-92c53300491e?w=400")
                    .latitude(45.2514)
                    .longitude(19.8290)
                    .rating(4.8)
                    .category("MEALS")
                    .build();

            Restaurant r3 = Restaurant.builder()
                    .name("Pasta & Co")
                    .description("Sveža domaća pasta sa raznovrsnim italijanskim sosovima.")
                    .address("Laze Telečkog 5, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400")
                    .latitude(45.2558)
                    .longitude(19.8451)
                    .rating(4.5)
                    .category("MEALS")
                    .build();

            r1 = restaurantRepository.save(r1);
            r2 = restaurantRepository.save(r2);
            r3 = restaurantRepository.save(r3);

            // Add default surprise bags
            SurpriseBag b1 = SurpriseBag.builder()
                    .restaurant(r1)
                    .name("Mix Slatko Pecivo")
                    .description("Mix krofni, kroasana i slatkih peciva iz današnje ponude.")
                    .originalPrice(600.0)
                    .discountedPrice(200.0)
                    .quantityAvailable(5)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(3))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            SurpriseBag b2 = SurpriseBag.builder()
                    .restaurant(r2)
                    .name("Index Sendvič Bag")
                    .description("Ukusni topli sendvič sa šunkom, sirom i urnebes salatom.")
                    .originalPrice(750.0)
                    .discountedPrice(250.0)
                    .quantityAvailable(3)
                    .pickupStartTime(LocalDateTime.now().plusHours(2))
                    .pickupEndTime(LocalDateTime.now().plusHours(4))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            surpriseBagRepository.save(b1);
            surpriseBagRepository.save(b2);

            log.info("Database seeding completed successfully!");
        }
    }

    public List<RestaurantDto> findNearby(Double userLat, Double userLng, Double radiusKm) {
        log.info("Querying restaurants near [{}, {}] within radius: {} km", userLat, userLng, radiusKm);
        List<Object[]> rawResults = restaurantRepository.findNearbyRestaurants(userLat, userLng, radiusKm);
        return rawResults.stream().map(row -> {
            Restaurant r = (Restaurant) row[0];
            Double dist = (Double) row[1];
            return mapToDto(r, dist);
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
