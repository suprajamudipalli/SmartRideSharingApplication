package com.rideshare.smart_ride_sharing_system.service;

import com.rideshare.smart_ride_sharing_system.model.Notification;
import com.rideshare.smart_ride_sharing_system.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Real-Time Notification Service
 * Sends instant notifications to users via WebSocket
 */
@Service
public class RealtimeNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Send notification to specific user
     */
    public void sendNotificationToUser(Long userId, String type, String title, String message) {
        sendNotificationToUser(userId, type, title, message, null, null);
    }

    /**
     * Send notification to specific user with booking info
     */
    public void sendNotificationToUser(Long userId, String type, String title, String message, Long bookingId, Map<String, Object> additionalData) {
        
        // Save to database
        Notification notification = new Notification(userId, type, title, message);
        notification.setBookingId(bookingId);
        
        if (additionalData != null) {
            notification.setData(additionalData.toString());
        }
        
        notificationRepository.save(notification);

        // Prepare WebSocket message
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", notification.getId());
        payload.put("type", type);
        payload.put("title", title);
        payload.put("message", message);
        payload.put("bookingId", bookingId);
        payload.put("timestamp", notification.getCreatedAt().toString());
        
        if (additionalData != null) {
            payload.putAll(additionalData);
        }

        // Send via WebSocket to specific user
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/notifications",
            payload
        );

        System.out.println("📧 Notification sent to user " + userId + ": " + title);
    }

    /**
     * Send booking status update
     */
    public void sendBookingStatusUpdate(Long userId, Long bookingId, String status, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", status);
        
        sendNotificationToUser(
            userId,
            "BOOKING_STATUS",
            "Booking Update",
            message,
            bookingId,
            data
        );
    }

    /**
     * Notify driver of new booking request
     */
    public void notifyDriverOfBooking(Long driverId, Long bookingId, String passengerName, String pickup, String destination) {
        Map<String, Object> data = new HashMap<>();
        data.put("passengerName", passengerName);
        data.put("pickup", pickup);
        data.put("destination", destination);
        
        sendNotificationToUser(
            driverId,
            "NEW_BOOKING_REQUEST",
            "New Ride Request! 🚗",
            passengerName + " wants a ride from " + pickup + " to " + destination,
            bookingId,
            data
        );
    }

    /**
     * Notify passenger that driver accepted
     */
    public void notifyPassengerDriverAccepted(Long passengerId, Long bookingId, String driverName, String vehicleInfo) {
        Map<String, Object> data = new HashMap<>();
        data.put("driverName", driverName);
        data.put("vehicleInfo", vehicleInfo);
        
        sendNotificationToUser(
            passengerId,
            "BOOKING_ACCEPTED",
            "Driver Found! 🎉",
            driverName + " accepted your ride request. Vehicle: " + vehicleInfo,
            bookingId,
            data
        );
    }

    /**
     * Notify passenger that ride started
     */
    public void notifyRideStarted(Long passengerId, Long bookingId) {
        sendNotificationToUser(
            passengerId,
            "RIDE_STARTED",
            "Ride Started! 🚗",
            "Your ride has started. Have a safe journey!",
            bookingId,
            null
        );
    }

    /**
     * Notify ride completed
     */
    public void notifyRideCompleted(Long userId, Long bookingId, Double fare) {
        Map<String, Object> data = new HashMap<>();
        data.put("fare", fare);
        
        sendNotificationToUser(
            userId,
            "RIDE_COMPLETED",
            "Ride Completed! ✅",
            "Your ride has been completed. Fare: ₹" + fare,
            bookingId,
            data
        );
    }

    /**
     * Notify payment success
     */
    public void notifyPaymentSuccess(Long userId, Long bookingId, Double amount) {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", amount);
        
        sendNotificationToUser(
            userId,
            "PAYMENT_SUCCESS",
            "Payment Successful! 💳",
            "Payment of ₹" + amount + " completed successfully",
            bookingId,
            data
        );
    }

    /**
     * Get all notifications for user
     */
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get unread notifications count
     */
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    /**
     * Mark notification as read
     */
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }

    /**
     * Mark all notifications as read for user
     */
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        notifications.forEach(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }
}
