package com.rideshare.smart_ride_sharing_system.service;

import com.rideshare.smart_ride_sharing_system.model.Ride;
import com.rideshare.smart_ride_sharing_system.model.User;
import com.rideshare.smart_ride_sharing_system.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserService userService;

    public Ride createRide(Ride ride) {
        if (ride.getDriverId() != null) {
            Optional<User> driverOpt = userService.getUserById(ride.getDriverId());
            if (driverOpt.isPresent()) {
                User driver = driverOpt.get();
                ride.setDriver(driver);
                ride.setVehicleType(driver.getVehicleType());
            } else {
                throw new RuntimeException("Driver not found");
            }
        }
        return rideRepository.save(ride);
    }

    public List<Ride> getAllRides() {
        return rideRepository.findAll();
    }

    public Optional<Ride> getRideById(Long id) {
        return rideRepository.findById(id);
    }

    public List<Ride> searchRides(String source, String destination, LocalDateTime datetime) {
        return rideRepository.findBySourceAndDestinationAndDatetimeAfter(source, destination, datetime);
    }

    public List<Ride> searchRidesWithFilters(String source, String destination, LocalDateTime datetime,
                                             Double priceMin, Double priceMax, String vehicleType, Double ratingMin) {
        List<Ride> rides = rideRepository.searchRides(source, destination, datetime, priceMin, priceMax, vehicleType, ratingMin);
        for (Ride ride : rides) {
            if (ride.getDriver() != null) {
                ride.setVehicleType(ride.getDriver().getVehicleType());
            }
        }
        return rides;
    }

    public Ride saveRide(Ride ride) {
        return rideRepository.save(ride);
    }

    public List<Ride> getRidesByDriver(Long driverId) {
        return rideRepository.findByDriver_Id(driverId);
    }

    public List<Ride> getAvailableRides() {
        List<Ride> rides = rideRepository.findAvailableRides();
        System.out.println("Available rides found: " + rides.size());
        for (Ride ride : rides) {
            if (ride.getDriver() != null) {
                ride.setVehicleType(ride.getDriver().getVehicleType());
            }
        }
        return rides;
    }

    // Add other methods: update, delete
}
