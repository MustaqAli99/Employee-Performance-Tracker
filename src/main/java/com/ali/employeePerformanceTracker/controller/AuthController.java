package com.ali.employeePerformanceTracker.controller;

import com.ali.employeePerformanceTracker.dto.AuthRequest;
import com.ali.employeePerformanceTracker.dto.AuthResponse;
import com.ali.employeePerformanceTracker.dto.RegisterRequest;
import com.ali.employeePerformanceTracker.entity.Role;
import com.ali.employeePerformanceTracker.entity.User;
import com.ali.employeePerformanceTracker.repository.RoleRepository;
import com.ali.employeePerformanceTracker.repository.UserRepository;
import com.ali.employeePerformanceTracker.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. REGISTRATION ENDPOINT
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        
        // Check if email is already taken
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        // Find the requested role in the database
        Role role = roleRepository.findByRoleName(request.getRoleName())
                .orElseGet(() -> {
                    // If the role doesn't exist in the DB yet, create it on the fly (helpful for initial setup)
                    Role newRole = new Role();
                    newRole.setRoleName(request.getRoleName());
                    return roleRepository.save(newRole);
                });

        // Create the new User entity
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        // Hash the password before saving!
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    // 2. LOGIN ENDPOINT
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthRequest authRequest) {
        try {
            // Spring Security will take over here and check the DB for the email and compare the hashed passwords
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );
        } catch (Exception e) {
            // If the password doesn't match, or email isn't found
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect email or password");
        }

        // If we reach this line, the user is 100% verified. Generate the JWT!
        final String jwt = jwtUtil.generateToken(authRequest.getEmail());

        // Return the token to the client
        return ResponseEntity.ok(new AuthResponse(jwt));
    }
}