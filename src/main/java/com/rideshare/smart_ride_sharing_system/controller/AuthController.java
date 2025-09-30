package com.rideshare.smart_ride_sharing_system.controller;

import com.rideshare.smart_ride_sharing_system.service.OtpService;
import com.rideshare.smart_ride_sharing_system.service.UserService;
import com.rideshare.smart_ride_sharing_system.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3002")  // allow React frontend
public class AuthController {

    private final OtpService otpService;
    private final UserService userService;
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    public AuthController(OtpService otpService, UserService userService) {
        this.otpService = otpService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestParam String email,
                                           @RequestParam String name,
                                           @RequestParam String password,
                                           @RequestParam(required = false) String phone,
                                           @RequestParam(defaultValue = "PASSENGER") String role) {

        Optional<User> existingUser = userService.getUserByEmail(email);
        if (existingUser.isPresent()) {
            return ResponseEntity.badRequest().body("User with this email already exists.");
        }

        User user = new User(name, email, phone, password, role, false);
        userService.saveUser(user);

        String otp = otpService.generateOtp();
        otpService.sendOtpEmail(email, otp);
        otpStorage.put(email, otp);

        return ResponseEntity.ok("OTP sent to " + email);
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam String email,
                                         @RequestParam String otp) {

        String storedOtp = otpStorage.get(email);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(email);

            Optional<User> userOpt = userService.getUserByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setVerified(true);
                userService.updateUser(user);
                return ResponseEntity.ok("✅ Email verified successfully!");
            }
        }
        return ResponseEntity.badRequest().body("❌ Invalid or expired OTP!");
    }
}
