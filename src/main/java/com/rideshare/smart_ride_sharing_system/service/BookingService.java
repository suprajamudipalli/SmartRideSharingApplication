package com.rideshare.smart_ride_sharing_system.service;

import com.rideshare.smart_ride_sharing_system.model.Booking;
import com.rideshare.smart_ride_sharing_system.model.User;
import com.rideshare.smart_ride_sharing_system.model.Ride;
import com.rideshare.smart_ride_sharing_system.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    public Booking createBooking(Booking booking) {
        if (booking.getPassengerId() != null) {
            Optional<User> passengerOpt = userService.getUserById(booking.getPassengerId());
            if (passengerOpt.isPresent()) {
                User passenger = passengerOpt.get();
                booking.setPassenger(passenger);
                if (booking.getPassengerName() == null || booking.getPassengerName().isEmpty()) {
                    booking.setPassengerName(passenger.getName());
                }
                if (booking.getPassengerEmail() == null || booking.getPassengerEmail().isEmpty()) {
                    booking.setPassengerEmail(passenger.getEmail());
                }
                if (booking.getPassengerPhone() == null || booking.getPassengerPhone().isEmpty()) {
                    booking.setPassengerPhone(passenger.getPhone());
                }
            } else {
                throw new RuntimeException("Passenger not found");
            }
        }
        if (booking.getRideId() != null) {
            Optional<Ride> rideOpt = rideService.getRideById(booking.getRideId());
            if (rideOpt.isPresent()) {
                booking.setRide(rideOpt.get());
            } else {
                throw new RuntimeException("Ride not found");
            }
        }
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("BOOKED");
        Booking savedBooking = bookingRepository.save(booking);

        // Reduce available seats in the ride
        Ride ride = booking.getRide();
        ride.setAvailableSeats(ride.getAvailableSeats() - booking.getSeatsBooked());
        rideService.saveRide(ride); // Need to add saveRide method

        return savedBooking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByPassenger(Long passengerId) {
        return bookingRepository.findByPassenger_Id(passengerId);
    }

    public List<Booking> getBookingsByDriver(Long driverId) {
        return bookingRepository.findByRide_Driver_Id(driverId);
    }

    public Booking cancelBooking(Long id) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus("CANCELLED");
            // Restore seats
            Ride ride = booking.getRide();
            ride.setAvailableSeats(ride.getAvailableSeats() + booking.getSeatsBooked());
            rideService.saveRide(ride);
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("Booking not found");
    }

    public Booking completeBooking(Long id) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus("COMPLETED");
            booking.setCompletedTime(LocalDateTime.now());
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("Booking not found");
    }

    public Booking addFeedback(Long id, Integer rating, String feedback) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setRating(rating);
            booking.setFeedback(feedback);
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("Booking not found");
    }
}
