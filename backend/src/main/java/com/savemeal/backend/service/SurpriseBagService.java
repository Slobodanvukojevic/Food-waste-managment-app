package com.savemeal.backend.service;

import com.savemeal.backend.dto.SurpriseBagDto;
import com.savemeal.backend.exception.ResourceNotFoundException;
import com.savemeal.backend.model.Restaurant;
import com.savemeal.backend.model.SurpriseBag;
import com.savemeal.backend.repository.RestaurantRepository;
import com.savemeal.backend.repository.SurpriseBagRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SurpriseBagService {

    private static final Logger log = LoggerFactory.getLogger(SurpriseBagService.class);
    private final SurpriseBagRepository surpriseBagRepository;
    private final RestaurantRepository restaurantRepository;

    public List<SurpriseBagDto> getAvailableBagsByRestaurant(Long restaurantId) {
        return surpriseBagRepository.findByRestaurantIdAndStatus(restaurantId, SurpriseBag.BagStatus.AVAILABLE)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public SurpriseBagDto createBag(SurpriseBagDto dto) {
        log.info("Creating a new Surprise Bag: {} for restaurant: {}", dto.getName(), dto.getRestaurantId());
        
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + dto.getRestaurantId()));

        SurpriseBag bag = SurpriseBag.builder()
                .restaurant(restaurant)
                .name(dto.getName())
                .description(dto.getDescription())
                .originalPrice(dto.getOriginalPrice())
                .discountedPrice(dto.getDiscountedPrice())
                .quantityAvailable(dto.getQuantityAvailable())
                .pickupStartTime(dto.getPickupStartTime())
                .pickupEndTime(dto.getPickupEndTime())
                .status(SurpriseBag.BagStatus.AVAILABLE)
                .build();

        SurpriseBag savedBag = surpriseBagRepository.save(bag);
        log.info("Successfully created bag with ID: {}", savedBag.getId());
        return mapToDto(savedBag);
    }

    public SurpriseBagDto getById(Long id) {
        SurpriseBag bag = surpriseBagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Surprise Bag not found with id: " + id));
        return mapToDto(bag);
    }

    private SurpriseBagDto mapToDto(SurpriseBag bag) {
        return SurpriseBagDto.builder()
                .id(bag.getId())
                .restaurantId(bag.getRestaurant().getId())
                .restaurantName(bag.getRestaurant().getName())
                .name(bag.getName())
                .description(bag.getDescription())
                .originalPrice(bag.getOriginalPrice())
                .discountedPrice(bag.getDiscountedPrice())
                .quantityAvailable(bag.getQuantityAvailable())
                .pickupStartTime(bag.getPickupStartTime())
                .pickupEndTime(bag.getPickupEndTime())
                .status(bag.getStatus().name())
                .build();
    }
}
