package com.campusplacement.controller;

import com.campusplacement.dto.*;
import com.campusplacement.entity.User;
import com.campusplacement.service.AuthService;
import com.campusplacement.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private OtpService otpService;
    
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthResponse>> signup(@RequestBody SignupRequest request) {
        try {
            System.out.println("[SIGNUP] Received request: name=" + request.getName() + ", email=" + request.getEmail());
            
            // Validate input
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Name is required", null)
                );
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Email is required", null)
                );
            }
            if (request.getPassword() == null || request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Password must be at least 6 characters", null)
                );
            }
            
            // Create user
            System.out.println("[SIGNUP] Creating user...");
            User user = authService.createUser(request.getName(), request.getEmail(), request.getPassword());
            System.out.println("[SIGNUP] User created with ID: " + user.getId());
            
            // Generate and send OTP
            System.out.println("[SIGNUP] Sending OTP to " + request.getEmail());
            otpService.generateAndSendOtp(request.getEmail());
            System.out.println("[SIGNUP] OTP sent successfully");
            
            AuthResponse response = new AuthResponse();
            response.setUserId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setIsVerified(false);
            response.setMessage("Signup successful. Please verify your email with the OTP sent to " + request.getEmail());
            
            return ResponseEntity.ok(
                new ApiResponse<>(true, "Signup successful. Check your email for OTP.", response)
            );
        } catch (Exception e) {
            System.err.println("[SIGNUP ERROR] " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, "Signup failed: " + e.getMessage(), null)
            );
        }
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@RequestBody VerifyOtpRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Email is required", null)
                );
            }
            if (request.getOtp() == null || request.getOtp().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "OTP is required", null)
                );
            }
            
            // Verify OTP
            if (!otpService.verifyOtp(request.getEmail(), request.getOtp())) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Invalid or expired OTP", null)
                );
            }
            
            // Mark user as verified
            User user = authService.verifyUserEmail(request.getEmail());
            
            AuthResponse response = new AuthResponse();
            response.setUserId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setIsVerified(true);
            response.setMessage("Email verified successfully");
            
            return ResponseEntity.ok(
                new ApiResponse<>(true, "Email verified successfully", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, "OTP verification failed: " + e.getMessage(), null)
            );
        }
    }
    
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Void>> resendOtp(@RequestBody ResendOtpRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Email is required")
                );
            }
            
            // Check if user exists
            User user = authService.findByEmail(request.getEmail());
            
            // Generate and send OTP
            otpService.generateAndSendOtp(request.getEmail());
            
            return ResponseEntity.ok(
                new ApiResponse<>(true, "OTP resent successfully to " + request.getEmail())
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, "Failed to resend OTP: " + e.getMessage())
            );
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Email is required", null)
                );
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Password is required", null)
                );
            }
            
            // Authenticate user
            User user = authService.authenticateUser(request.getEmail(), request.getPassword());
            
            AuthResponse response = new AuthResponse();
            response.setUserId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setIsVerified(true);
            response.setMessage("Login successful");
            
            return ResponseEntity.ok(
                new ApiResponse<>(true, "Login successful", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, "Login failed: " + e.getMessage(), null)
            );
        }
    }
    
    @GetMapping("/validate-token")
    public ResponseEntity<ApiResponse<AuthResponse>> validateToken(@RequestParam String email) {
        try {
            User user = authService.findByEmail(email);
            
            AuthResponse response = new AuthResponse();
            response.setUserId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setIsVerified(user.getIsVerified());
            
            return ResponseEntity.ok(
                new ApiResponse<>(true, "Token is valid", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, "Invalid token", null)
            );
        }
    }
}
