package com.savemeal.backend.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Representing a partner Restaurant in the SaveMeal eco-system.
 * 
 * DESIGN PRACTICE: For production GIS queries, we can use Hibernate Spatial mapping
 * (e.g. org.locationtech.jts.geom.Point) with a PostGIS geometry column. 
 * For simplicity and broad compatibility (e.g., standard relational DB setups), 
 * we use standard latitude and longitude fields with highly efficient SQL formulas (Haversine) 
 * which can be indexed via custom expression indexes or computed on the database side.
 */
@Entity
@Table(name = "restaurants", indexes = {
    @Index(name = "idx_restaurant_coords", columnList = "latitude, longitude")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String address;

    private String imageUrl;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    private Double rating;

    private String category; // e.g. BAKERY, VEGAN, MEALS, GROCERIES

    // Spatial Column example (commented out for compile safety if Hibernate Spatial is not bound to a running PostGIS)
    /*
    @Column(columnDefinition = "geometry(Point, 4326)")
    private org.locationtech.jts.geom.Point location;
    */
}
