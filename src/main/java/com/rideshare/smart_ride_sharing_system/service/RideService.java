package com.rideshare.smart_ride_sharing_system.service;

import com.rideshare.smart_ride_sharing_system.dto.DistanceResponse;
import com.rideshare.smart_ride_sharing_system.dto.FareCalculationRequest;
import com.rideshare.smart_ride_sharing_system.dto.FareCalculationResponse;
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

    @Autowired
    private FareCalculationService fareCalculationService;

    @Autowired
    private OSRMService osrmService;

    public Ride createRide(Ride ride) {
        System.out.println("=== Creating Ride ===");
        System.out.println("Source: " + ride.getSource());
        System.out.println("Destination: " + ride.getDestination());
        System.out.println("DateTime: " + ride.getDatetime());
        System.out.println("Available Seats: " + ride.getAvailableSeats());
        System.out.println("Driver ID: " + ride.getDriverId());
        
        if (ride.getDriverId() != null) {
            Optional<User> driverOpt = userService.getUserById(ride.getDriverId());
            if (driverOpt.isPresent()) {
                User driver = driverOpt.get();
                ride.setDriver(driver);
                ride.setVehicleType(driver.getVehicleType());
                System.out.println("Driver found: " + driver.getName());
                
                // Calculate fare automatically if not provided
                if (ride.getPrice() == 0 || ride.getDistanceKm() == null) {
                    try {
                        FareCalculationRequest fareRequest = new FareCalculationRequest(
                            ride.getSource(),
                            ride.getDestination(),
                            driver.getVehicleType(),
                            ride.getAvailableSeats()
                        );
                        
                        FareCalculationResponse fareResponse = fareCalculationService.calculateFare(fareRequest);
                        
                        if (fareResponse.isSuccess()) {
                            ride.setDistanceKm(fareResponse.getDistanceInKm());
                            ride.setBaseFare(fareResponse.getBaseFare());
                            ride.setPerKmRate(fareResponse.getPerKmRate());
                            ride.setPrice(fareResponse.getTotalFare());
                            
                            // Also get duration
                            DistanceResponse distanceResponse = osrmService.calculateDistance(
                                ride.getSource(), ride.getDestination()
                            );
                            if (distanceResponse.isSuccess()) {
                                ride.setDurationMinutes(distanceResponse.getDurationInMinutes());
                            }
                            
                            System.out.println("Auto-calculated fare: ₹" + ride.getPrice() + 
                                             " for " + ride.getDistanceKm() + " km");
                        }
                    } catch (Exception e) {
                        System.out.println("Could not auto-calculate fare: " + e.getMessage());
                        // Continue with manual price if auto-calculation fails
                    }
                }
            } else {
                throw new RuntimeException("Driver not found");
            }
        }
        
        Ride savedRide = rideRepository.save(ride);
        System.out.println("Ride saved with ID: " + savedRide.getId());
        return savedRide;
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
