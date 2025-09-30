package com.rideshare.smart_ride_sharing_system;

import com.rideshare.smart_ride_sharing_system.model.Ride;
import com.rideshare.smart_ride_sharing_system.model.User;
import com.rideshare.smart_ride_sharing_system.repository.RideRepository;
import com.rideshare.smart_ride_sharing_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RideRepository rideRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create sample users if not exist
        if (userRepository.count() == 0) {
            User driver1 = new User();
            driver1.setName("John Doe");
            driver1.setEmail("john@example.com");
            driver1.setPassword("$2a$10$examplehashedpassword"); // hashed password
            driver1.setPhone("1234567890");
            driver1.setRole("DRIVER");
            driver1.setVehicleModel("Toyota Camry");
            driver1.setVehicleType("Sedan");
            driver1.setVerified(true);
            userRepository.save(driver1);

            User driver2 = new User();
            driver2.setName("Jane Smith");
            driver2.setEmail("jane@example.com");
            driver2.setPassword("$2a$10$examplehashedpassword");
            driver2.setPhone("0987654321");
            driver2.setRole("DRIVER");
            driver2.setVehicleModel("Honda Civic");
            driver2.setVehicleType("Sedan");
            driver2.setVerified(true);
            userRepository.save(driver2);

            User passenger1 = new User();
            passenger1.setName("Alice Johnson");
            passenger1.setEmail("alice@example.com");
            passenger1.setPassword("$2a$10$examplehashedpassword");
            passenger1.setPhone("1112223333");
            passenger1.setRole("PASSENGER");
            passenger1.setVerified(true);
            userRepository.save(passenger1);
        }

        // Create sample rides if not exist
        if (rideRepository.count() == 0) {
            User driver1 = userRepository.findByEmail("john@example.com").orElse(null);
            User driver2 = userRepository.findByEmail("jane@example.com").orElse(null);

            if (driver1 != null) {
                Ride ride1 = new Ride();
                ride1.setSource("New York");
                ride1.setDestination("Boston");
                ride1.setDatetime(LocalDateTime.now().plusHours(1));
                ride1.setPrice(50.0);
                ride1.setAvailableSeats(3);
                ride1.setDriver(driver1);
                rideRepository.save(ride1);

                Ride ride2 = new Ride();
                ride2.setSource("Los Angeles");
                ride2.setDestination("San Francisco");
                ride2.setDatetime(LocalDateTime.now().plusHours(2));
                ride2.setPrice(40.0);
                ride2.setAvailableSeats(2);
                ride2.setDriver(driver1);
                rideRepository.save(ride2);
            }

            if (driver2 != null) {
                Ride ride3 = new Ride();
                ride3.setSource("Chicago");
                ride3.setDestination("Detroit");
                ride3.setDatetime(LocalDateTime.now().plusHours(3));
                ride3.setPrice(30.0);
                ride3.setAvailableSeats(4);
                ride3.setDriver(driver2);
                rideRepository.save(ride3);
            }
        }
    }
}
