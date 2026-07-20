package com.savemeal.restaurantservice.controller;

import com.savemeal.restaurantservice.dto.SurpriseBagDto;
import com.savemeal.restaurantservice.service.SurpriseBagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/surprise-bags")
@RequiredArgsConstructor
public class SurpriseBagController {

    private final SurpriseBagService surpriseBagService;

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<SurpriseBagDto>> getBagsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(surpriseBagService.getAvailableBagsByRestaurant(restaurantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SurpriseBagDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(surpriseBagService.getById(id));
    }

    @PostMapping
    public ResponseEntity<SurpriseBagDto> createBag(@RequestBody SurpriseBagDto dto) {
        return ResponseEntity.ok(surpriseBagService.createBag(dto));
    }

    @PutMapping("/{id}/decrease-stock")
    public ResponseEntity<SurpriseBagDto> decreaseStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(surpriseBagService.decreaseStock(id, quantity));
    }
}
