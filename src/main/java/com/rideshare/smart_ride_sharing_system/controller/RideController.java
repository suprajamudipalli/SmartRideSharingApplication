package com.rideshare.smart_ride_sharing_system.controller;

import com.rideshare.smart_ride_sharing_system.model.Ride;
import com.rideshare.smart_ride_sharing_system.model.User;
import com.rideshare.smart_ride_sharing_system.service.RideService;
import com.rideshare.smart_ride_sharing_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/rides")
public class RideController {

    @Autowired
    private RideService rideService;

    @Autowired
    private UserService userService;

    // ✅ Create Ride
    @PostMapping("/create")
    public ResponseEntity<Ride> createRide(@RequestBody Ride ride) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        System.out.println("Creating ride for user: " + email);
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            User driver = userOpt.get();
            ride.setDriverId(driver.getId());
            System.out.println("Driver ID: " + driver.getId() + ", Name: " + driver.getName());
        } else {
            throw new RuntimeException("User not found");
        }
        Ride createdRide = rideService.createRide(ride);
        System.out.println("Ride created successfully with ID: " + createdRide.getId());
        return ResponseEntity.ok(createdRide);
    }

    // ✅ Get all rides
    @GetMapping
    public ResponseEntity<List<Ride>> getAllRides() {
        return ResponseEntity.ok(rideService.getAllRides());
    }

    // ✅ Get single ride
    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRideById(@PathVariable Long id) {
        return rideService.getRideById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Search rides
    @GetMapping("/search")
    public ResponseEntity<List<Ride>> searchRides(@RequestParam String source,
                                                  @RequestParam String destination,
                                                  @RequestParam String datetime,
                                                  @RequestParam(required = false) Double priceMin,
                                                  @RequestParam(required = false) Double priceMax,
                                                  @RequestParam(required = false) String vehicleType,
                                                  @RequestParam(required = false) Double ratingMin) {
        LocalDateTime dt = LocalDateTime.parse(datetime);
        return ResponseEntity.ok(rideService.searchRidesWithFilters(source, destination, dt, priceMin, priceMax, vehicleType, ratingMin));
    }

    // ✅ Get rides by driver
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Ride>> getRidesByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(rideService.getRidesByDriver(driverId));
    }

    // ✅ Get available rides
    @GetMapping("/available")
    public ResponseEntity<List<Ride>> getAvailableRides() {
        return ResponseEntity.ok(rideService.getAvailableRides());
    }
}
