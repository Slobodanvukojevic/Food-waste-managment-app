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
                    .description("Najstarija pekara u gradu sa čuvenim burekom i vrućim pecivom.")
                    .address("Dunavska 10, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400")
                    .latitude(45.2570)
                    .longitude(19.8475)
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

            Restaurant r4 = Restaurant.builder()
                    .name("Organico")
                    .description("Hladno ceđeni detox sokovi od organskog đumbira, limuna i jabuke.")
                    .address("Stražilovska 14, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1622597467836-f38240662c8b?w=400")
                    .latitude(45.2490)
                    .longitude(19.8465)
                    .rating(4.9)
                    .category("GROCERIES")
                    .build();

            Restaurant r5 = Restaurant.builder()
                    .name("Restoran Sokače")
                    .description("Gourmet Leskovački Roštilj, mesni ćevapi, pljeskavice i sveže lepinje.")
                    .address("Pap Pavla 10, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=400")
                    .latitude(45.2530)
                    .longitude(19.8390)
                    .rating(4.6)
                    .category("MEALS")
                    .build();

            Restaurant r6 = Restaurant.builder()
                    .name("Idea Detelinara")
                    .description("Sveže voće, grčki jogurti i integralni hleb pred zatvaranje.")
                    .address("Rumenačka 150, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1534723452862-4c874018d66d?w=400")
                    .latitude(45.2680)
                    .longitude(19.8180)
                    .rating(4.2)
                    .category("GROCERIES")
                    .build();

            Restaurant r7 = Restaurant.builder()
                    .name("Pekara Kao Nekad")
                    .description("Starinske domaće vanilice i slane pogačice sa čvarcima.")
                    .address("Bulevar Evrope 22, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1589367920969-ab8e050eb0e9?w=400")
                    .latitude(45.2450)
                    .longitude(19.8150)
                    .rating(4.7)
                    .category("BAKERY")
                    .build();

            Restaurant r8 = Restaurant.builder()
                    .name("Bistro La Force")
                    .description("Bistro Italijanski Obrok, izbor paste sa sosom od tartufa.")
                    .address("Maksima Gorkog 12, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1514933651103-005eec06c04b?w=400")
                    .latitude(45.2485)
                    .longitude(19.8450)
                    .rating(4.4)
                    .category("MEALS")
                    .build();

            Restaurant r9 = Restaurant.builder()
                    .name("Maslina Zdrava Hrana")
                    .description("Grčke kalamata masline, bademi i organsko bundevino seme.")
                    .address("Bulevar Cara Lazara 45, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1498837167922-ddd27525d352?w=400")
                    .latitude(45.2420)
                    .longitude(19.8350)
                    .rating(4.8)
                    .category("GROCERIES")
                    .build();

            Restaurant r10 = Restaurant.builder()
                    .name("Limanac Kuvana Jela")
                    .description("Ekspres Ručak Dana, domaći pasulj sa kobasicom ili punjene paprike.")
                    .address("Narodnog fronta 20, Novi Sad")
                    .imageUrl("https://images.unsplash.com/photo-1547592180-85f173990554?w=400")
                    .latitude(45.2380)
                    .longitude(19.8395)
                    .rating(4.5)
                    .category("MEALS")
                    .build();

            r1 = restaurantRepository.save(r1);
            r2 = restaurantRepository.save(r2);
            r3 = restaurantRepository.save(r3);
            r4 = restaurantRepository.save(r4);
            r5 = restaurantRepository.save(r5);
            r6 = restaurantRepository.save(r6);
            r7 = restaurantRepository.save(r7);
            r8 = restaurantRepository.save(r8);
            r9 = restaurantRepository.save(r9);
            r10 = restaurantRepository.save(r10);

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

            SurpriseBag b3 = SurpriseBag.builder()
                    .restaurant(r3)
                    .name("Italijanska Večera")
                    .description("Sveža domaća pasta i salata.")
                    .originalPrice(1200.0)
                    .discountedPrice(400.0)
                    .quantityAvailable(2)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(2))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            SurpriseBag b4 = SurpriseBag.builder()
                    .restaurant(r4)
                    .name("Sveži Voćni Sokovi")
                    .description("Hladno ceđeni detox sokovi od organskog đumbira, limuna i jabuke.")
                    .originalPrice(1200.0)
                    .discountedPrice(390.0)
                    .quantityAvailable(4)
                    .pickupStartTime(LocalDateTime.now().plusHours(2))
                    .pickupEndTime(LocalDateTime.now().plusHours(3))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            SurpriseBag b5 = SurpriseBag.builder()
                    .restaurant(r5)
                    .name("Gourmet Leskovački Roštilj")
                    .description("Mesni ćevapi, pljeskavice i sveže lepinje sa roštilja.")
                    .originalPrice(1700.0)
                    .discountedPrice(550.0)
                    .quantityAvailable(4)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(4))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            SurpriseBag b6 = SurpriseBag.builder()
                    .restaurant(r6)
                    .name("Idea Zdravi Paket")
                    .description("Sveže voće, grčki jogurti i integralni hleb pred zatvaranje.")
                    .originalPrice(1100.0)
                    .discountedPrice(360.0)
                    .quantityAvailable(7)
                    .pickupStartTime(LocalDateTime.now().plusHours(3))
                    .pickupEndTime(LocalDateTime.now().plusHours(4))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            SurpriseBag b7 = SurpriseBag.builder()
                    .restaurant(r7)
                    .name("Vanilice & Pogačice Paket")
                    .description("Starinske domaće vanilice i slane pogačice sa čvarcima.")
                    .originalPrice(1300.0)
                    .discountedPrice(430.0)
                    .quantityAvailable(3)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(2))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();
                    
            SurpriseBag b8 = SurpriseBag.builder()
                    .restaurant(r8)
                    .name("Bistro Italijanski Obrok")
                    .description("Izbor paste sa sosom od tartufa ili svežeg rižota.")
                    .originalPrice(2200.0)
                    .discountedPrice(730.0)
                    .quantityAvailable(3)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(3))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();
                    
            SurpriseBag b9 = SurpriseBag.builder()
                    .restaurant(r9)
                    .name("Masline i Grickalice Paket")
                    .description("Grčke kalamata masline, bademi i organsko bundevino seme.")
                    .originalPrice(1600.0)
                    .discountedPrice(520.0)
                    .quantityAvailable(5)
                    .pickupStartTime(LocalDateTime.now().plusHours(2))
                    .pickupEndTime(LocalDateTime.now().plusHours(4))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();
                    
            SurpriseBag b10 = SurpriseBag.builder()
                    .restaurant(r10)
                    .name("Ekspres Ručak Dana")
                    .description("Domaći pasulj sa kobasicom ili punjene paprike sa salatom.")
                    .originalPrice(1000.0)
                    .discountedPrice(330.0)
                    .quantityAvailable(6)
                    .pickupStartTime(LocalDateTime.now().plusHours(1))
                    .pickupEndTime(LocalDateTime.now().plusHours(2))
                    .status(SurpriseBag.BagStatus.AVAILABLE)
                    .build();

            surpriseBagRepository.save(b1);
            surpriseBagRepository.save(b2);
            surpriseBagRepository.save(b3);
            surpriseBagRepository.save(b4);
            surpriseBagRepository.save(b5);
            surpriseBagRepository.save(b6);
            surpriseBagRepository.save(b7);
            surpriseBagRepository.save(b8);
            surpriseBagRepository.save(b9);
            surpriseBagRepository.save(b10);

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
