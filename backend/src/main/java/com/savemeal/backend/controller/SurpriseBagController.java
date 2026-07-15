package com.savemeal.backend.controller;

import com.savemeal.backend.dto.SurpriseBagDto;
import com.savemeal.backend.service.SurpriseBagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bags")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SurpriseBagController {

    private final SurpriseBagService surpriseBagService;

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<SurpriseBagDto>> getBagsByRestaurant(@PathVariable("restaurantId") Long restaurantId) {
        return ResponseEntity.ok(surpriseBagService.getAvailableBagsByRestaurant(restaurantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SurpriseBagDto> getBagById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(surpriseBagService.getById(id));
    }

    /**
     * Partner (Ugostitelj) API endpoint to create a bag.
     * To be integrated with future partner apps/screens.
     */
    @PostMapping
    public ResponseEntity<SurpriseBagDto> createBag(@RequestBody SurpriseBagDto dto) {
        return new ResponseEntity<>(surpriseBagService.createBag(dto), HttpStatus.CREATED);
    }
}
