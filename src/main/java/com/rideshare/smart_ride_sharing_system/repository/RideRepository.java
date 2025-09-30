package com.rideshare.smart_ride_sharing_system.repository;

import com.rideshare.smart_ride_sharing_system.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    // Find rides by source, destination, and date
    List<Ride> findBySourceAndDestinationAndDatetimeAfter(String source, String destination, LocalDateTime datetime);

    // Search with filters
    @Query("SELECT r FROM Ride r LEFT JOIN FETCH r.driver WHERE r.source = :source AND r.destination = :destination AND r.datetime > :datetime " +
           "AND (:priceMin IS NULL OR r.price >= :priceMin) AND (:priceMax IS NULL OR r.price <= :priceMax) " +
           "AND (:vehicleType IS NULL OR r.driver.vehicleType = :vehicleType) " +
           "AND (:ratingMin IS NULL OR r.driver.rating >= :ratingMin)")
    List<Ride> searchRides(@Param("source") String source, @Param("destination") String destination,
                           @Param("datetime") LocalDateTime datetime,
                           @Param("priceMin") Double priceMin, @Param("priceMax") Double priceMax,
                           @Param("vehicleType") String vehicleType, @Param("ratingMin") Double ratingMin);

    List<Ride> findByDriver_Id(Long driverId);

    @Query("SELECT r FROM Ride r WHERE r.availableSeats > 0 AND r.datetime > CURRENT_TIMESTAMP")
    List<Ride> findAvailableRides();
}
