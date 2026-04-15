package com.ali.employeePerformanceTracker.controller;

import com.ali.employeePerformanceTracker.dto.DailyLogRequest;
import com.ali.employeePerformanceTracker.service.DailyLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logs")
public class DailyLogController {

    @Autowired
    private DailyLogService dailyLogService;

    @PostMapping("/add")
    public ResponseEntity<?> addDailyLog(@RequestBody DailyLogRequest request) {
        
        // Grab the employee's email from their JWT token
        String loggedInUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            dailyLogService.addLog(request, loggedInUserEmail);
            return ResponseEntity.ok("Daily log added successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}