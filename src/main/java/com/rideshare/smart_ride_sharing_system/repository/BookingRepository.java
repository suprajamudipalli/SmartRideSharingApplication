package com.rideshare.smart_ride_sharing_system.repository;

import com.rideshare.smart_ride_sharing_system.model.Booking;
import com.rideshare.smart_ride_sharing_system.model.User;
import com.rideshare.smart_ride_sharing_system.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByPassenger(User passenger);
    List<Booking> findByRide(Ride ride);

    @Query("SELECT b FROM Booking b JOIN FETCH b.ride WHERE b.passenger.id = :passengerId")
    List<Booking> findByPassenger_Id(@Param("passengerId") Long passengerId);

    @Query("SELECT b FROM Booking b JOIN FETCH b.ride WHERE b.ride.driver.id = :driverId")
    List<Booking> findByRide_Driver_Id(@Param("driverId") Long driverId);
}
