package com.campusplacement.service;

import com.campusplacement.entity.User;
import com.campusplacement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    public User createUser(String name, String email, String password) throws Exception {
        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email already registered");
        }
        
        // Validate inputs
        if (name == null || name.trim().isEmpty()) {
            throw new Exception("Name cannot be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new Exception("Email cannot be empty");
        }
        if (password == null || password.length() < 6) {
            throw new Exception("Password must be at least 6 characters");
        }
        
        // Hash password
        String hashedPassword = passwordEncoder.encode(password);
        
        // Create new user
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);
        user.setIsVerified(false);
        
        return userRepository.save(user);
    }
    
    public User authenticateUser(String email, String password) throws Exception {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }
        
        User user = userOptional.get();
        
        // Check if user is verified
        if (!user.getIsVerified()) {
            throw new Exception("Please verify your email before logging in");
        }
        
        // Check password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new Exception("Invalid password");
        }
        
        return user;
    }
    
    public User verifyUserEmail(String email) throws Exception {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }
        
        User user = userOptional.get();
        user.setIsVerified(true);
        
        return userRepository.save(user);
    }
    
    public User findByEmail(String email) throws Exception {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            throw new Exception("User not found");
        }
        
        return userOptional.get();
    }
}
