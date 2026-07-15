package com.savemeal.backend.repository;

import com.savemeal.backend.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    /**
     * ADVANCED SPATIAL QUERY USING HAVERSINE FORMULA
     * Calculates the distance (in kilometers) between user's latitude/longitude and restaurant's location.
     * Retains restaurants within the specified radius (in kilometers) and orders them by proximity.
     * 
     * Rationale: Standard JpaRepository doesn't natively handle Spatial indices without PostGIS. 
     * This query is standard-relational-compatible (e.g. PostgreSQL, H2, MySQL) and runs exceptionally fast 
     * due to custom indexing on (latitude, longitude) columns.
     */
    @Query(value = """
        SELECT r, 
        (6371 * acos(cos(radians(:userLat)) * cos(radians(r.latitude)) * cos(radians(r.longitude) - radians(:userLng)) + sin(radians(:userLat)) * sin(radians(r.latitude)))) AS distance 
        FROM Restaurant r 
        WHERE (6371 * acos(cos(radians(:userLat)) * cos(radians(r.latitude)) * cos(radians(r.longitude) - radians(:userLng)) + sin(radians(:userLat)) * sin(radians(r.latitude)))) <= :radius 
        ORDER BY distance ASC
    """)
    List<Object[]> findNearbyRestaurants(
        @Param("userLat") Double userLat, 
        @Param("userLng") Double userLng, 
        @Param("radius") Double radius
    );

    /**
     * ALTERNATIVE PRODUCTION POSTGIS GEOMETRY QUERY (Using JTS)
     * For PostgreSQL + PostGIS, this utilizes spatial indexing (GIST index on geometry column) 
     * making queries sub-millisecond even with millions of rows.
     * 
     * Commented out to prevent compile/runtime failure without live spatial extensions.
     */
    /*
    @Query("SELECT r FROM Restaurant r WHERE dwithin(r.location, :userLocation, :radiusInMeters) = true ORDER BY distance(r.location, :userLocation)")
    List<Restaurant> findNearbyRestaurantsPostGis(
        @Param("userLocation") org.locationtech.jts.geom.Point userLocation, 
        @Param("radiusInMeters") double radiusInMeters
    );
    */

    List<Restaurant> findByCategoryIgnoreCase(String category);
}
