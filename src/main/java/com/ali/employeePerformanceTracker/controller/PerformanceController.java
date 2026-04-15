package com.ali.employeePerformanceTracker.controller;

import com.ali.employeePerformanceTracker.entity.PerformanceMetric;
import com.ali.employeePerformanceTracker.repository.UserRepository;
import com.ali.employeePerformanceTracker.service.PerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/performance")
public class PerformanceController {

    @Autowired
    private PerformanceService performanceService;

    // GET endpoint to fetch a specific user's scorecard
    @GetMapping("/{userId}")
    public ResponseEntity<?> getEmployeePerformance(@PathVariable Long userId) {
        try {
            // This single line triggers the entire calculation algorithm!
            PerformanceMetric metric = performanceService.calculateAndGetPerformance(userId);
            return ResponseEntity.ok(metric);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/my-score")
    public ResponseEntity<?> getMyScore() {
        // Find out who is making the request using their token
        String loggedInEmail = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        
        try {
            // Look up their ID from the database using their email
            com.ali.employeePerformanceTracker.entity.User user = userRepository.findByEmail(loggedInEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Run the algorithm using that ID!
            PerformanceMetric metric = performanceService.calculateAndGetPerformance(user.getUserId());
            return ResponseEntity.ok(metric);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
 // Add this to PerformanceController.java
    @GetMapping("/all")
    public ResponseEntity<?> getAllTeamPerformance() {
        String loggedInEmail = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        com.ali.employeePerformanceTracker.entity.User user = userRepository.findByEmail(loggedInEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Security Check: Are they a Manager?
        if ("ROLE_MANAGER".equals(user.getRole().getRoleName())) {
            return ResponseEntity.ok(performanceService.getAllTeamMetrics());
        } else {
            return ResponseEntity.status(403).body("Access Denied: Managers only.");
        }
    }
    
}