package com.campusplacement.service;

import com.campusplacement.entity.OtpVerification;
import com.campusplacement.repository.OtpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {
    
    @Autowired
    private OtpRepository otpRepository;
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${app.otp.expiry-minutes:10}")
    private Integer otpExpiryMinutes;
    
    @Value("${app.otp.length:6}")
    private Integer otpLength;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public String generateAndSendOtp(String email) throws Exception {
        try {
            // Delete old OTP if exists
            otpRepository.deleteByEmailAndVerifiedFalse(email);
            
            // Generate OTP
            String otp = generateOtp();
            System.out.println("[OTP] Generated OTP for " + email + ": " + otp);
            
            // Save OTP
            OtpVerification otpVerification = new OtpVerification();
            otpVerification.setEmail(email);
            otpVerification.setOtp(otp);
            otpVerification.setExpiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
            otpVerification.setVerified(false);
            otpRepository.save(otpVerification);
            System.out.println("[OTP] Saved OTP to database for " + email);
            
            // Send email
            sendOtpEmail(email, otp);
            System.out.println("[OTP] Email sent successfully to " + email);
            
            return otp;
        } catch (Exception e) {
            System.err.println("[OTP ERROR] Failed to generate and send OTP for " + email + ": " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    public boolean verifyOtp(String email, String otp) {
        Optional<OtpVerification> otpRecord = otpRepository.findByEmailAndVerifiedFalse(email);
        
        if (otpRecord.isEmpty()) {
            return false;
        }
        
        OtpVerification verification = otpRecord.get();
        
        // Check if OTP is expired
        if (verification.isExpired()) {
            return false;
        }
        
        // Check if OTP matches
        if (!verification.getOtp().equals(otp)) {
            return false;
        }
        
        // Mark as verified
        verification.setVerified(true);
        otpRepository.save(verification);
        
        return true;
    }
    
    private String generateOtp() {
        Random random = new Random();
        int otp = random.nextInt((int) Math.pow(10, otpLength));
        return String.format("%0" + otpLength + "d", otp);
    }
    
    private void sendOtpEmail(String email, String otp) throws Exception {
        try {
            System.out.println("[MAIL] Preparing email for " + email);
            System.out.println("[MAIL] Using SMTP from: " + fromEmail);
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Campus Placement Companion - Your OTP");
            message.setText("Your OTP for email verification is: " + otp + "\n\n" +
                    "This OTP will expire in " + otpExpiryMinutes + " minutes.\n\n" +
                    "Do not share this OTP with anyone.\n\n" +
                    "Best regards,\n" +
                    "Campus Placement Companion Team");
            
            System.out.println("[MAIL] Sending email via JavaMailSender...");
            mailSender.send(message);
            System.out.println("[MAIL] Email sent successfully");
        } catch (Exception e) {
            System.err.println("[MAIL ERROR] Failed to send email: " + e.getMessage());
            System.err.println("[MAIL ERROR] SMTP Username: " + fromEmail);
            e.printStackTrace();
            throw e;
        }
    }
}
