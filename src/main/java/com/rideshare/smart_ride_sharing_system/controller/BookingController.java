package com.rideshare.smart_ride_sharing_system.controller;

import com.rideshare.smart_ride_sharing_system.model.Booking;
import com.rideshare.smart_ride_sharing_system.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // ✅ Create Booking
    @PostMapping("/create")
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        System.out.println("Creating booking:");
        System.out.println("  Ride ID: " + booking.getRideId());
        System.out.println("  Passenger ID: " + booking.getPassengerId());
        System.out.println("  Seats: " + booking.getSeatsBooked());
        System.out.println("  Passenger Name: " + booking.getPassengerName());
        System.out.println("  Passenger Email: " + booking.getPassengerEmail());
        System.out.println("  Passenger Phone: " + booking.getPassengerPhone());
        System.out.println("  Pickup Location: " + booking.getPickupLocation());
        
        Booking created = bookingService.createBooking(booking);
        System.out.println("Booking created with ID: " + created.getId());
        return ResponseEntity.ok(created);
    }

    // ✅ Get all bookings
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    // ✅ Get booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Get bookings by passenger
    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<Booking>> getBookingsByPassenger(@PathVariable Long passengerId) {
        return ResponseEntity.ok(bookingService.getBookingsByPassenger(passengerId));
    }

    // ✅ Get bookings by driver
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Booking>> getBookingsByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(bookingService.getBookingsByDriver(driverId));
    }

    // Cancel booking
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

    // Complete booking
    @PutMapping("/{id}/complete")
    public ResponseEntity<Booking> completeBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.completeBooking(id));
    }

    // Add feedback
    @PutMapping("/{id}/feedback")
    public ResponseEntity<Booking> addFeedback(@PathVariable Long id, @RequestBody FeedbackRequest feedback) {
        return ResponseEntity.ok(bookingService.addFeedback(id, feedback.getRating(), feedback.getFeedback()));
    }

    public static class FeedbackRequest {
        private Integer rating;
        private String feedback;

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
    }
}
