package com.savemeal.orderservice.client;

import com.savemeal.orderservice.client.dto.SurpriseBagDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "restaurant-service", path = "/api/surprise-bags")
public interface RestaurantClient {
    @GetMapping("/{id}")
    SurpriseBagDto getBagById(@PathVariable("id") Long id);

    @PutMapping("/{id}/decrease-stock")
    SurpriseBagDto decreaseStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") Integer quantity
    );
}
