package com.savemeal.restaurantservice.service;

import com.savemeal.restaurantservice.dto.SurpriseBagDto;
import com.savemeal.restaurantservice.exception.ResourceNotFoundException;
import com.savemeal.restaurantservice.model.Restaurant;
import com.savemeal.restaurantservice.model.SurpriseBag;
import com.savemeal.restaurantservice.repository.RestaurantRepository;
import com.savemeal.restaurantservice.repository.SurpriseBagRepository;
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
        return mapToDto(savedBag);
    }

    public SurpriseBagDto getById(Long id) {
        SurpriseBag bag = surpriseBagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Surprise Bag not found with id: " + id));
        return mapToDto(bag);
    }

    @Transactional
    public SurpriseBagDto decreaseStock(Long id, Integer quantity) {
        log.info("Decreasing stock for bag ID: {} by quantity: {}", id, quantity);
        SurpriseBag bag = surpriseBagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Surprise Bag not found with id: " + id));

        if (bag.getStatus() != SurpriseBag.BagStatus.AVAILABLE || bag.getQuantityAvailable() < quantity) {
            throw new IllegalArgumentException("Insufficient inventory available. Available: " + bag.getQuantityAvailable());
        }

        int updated = bag.getQuantityAvailable() - quantity;
        bag.setQuantityAvailable(updated);
        if (updated == 0) {
            bag.setStatus(SurpriseBag.BagStatus.SOLD_OUT);
            log.info("Surprise Bag ID: {} is now SOLD_OUT", id);
        }

        SurpriseBag saved = surpriseBagRepository.save(bag);
        return mapToDto(saved);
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
