package com.ali.employeePerformanceTracker.controller;

import com.ali.employeePerformanceTracker.dto.TaskRequest;
import com.ali.employeePerformanceTracker.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/create")
    public ResponseEntity<?> createTask(@RequestBody TaskRequest request) {
        
        // MAGIC TRICK: We get the email of the person making the request directly from their JWT token!
        String loggedInUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            // Hand the request and the manager's email to the Service layer
            taskService.createTask(request, loggedInUserEmail);
            return ResponseEntity.ok("Task assigned successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
 // ... inside TaskController.java ...

    @PutMapping("/update-status")
    public ResponseEntity<?> updateStatus(@RequestBody com.ali.employeePerformanceTracker.dto.TaskStatusUpdateRequest request) {
        
        // Find out exactly who is making this request using their JWT token
        String loggedInUserEmail = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            // Hand the request to the Service layer
            taskService.updateTaskStatus(request, loggedInUserEmail);
            return ResponseEntity.ok("Task status updated to: " + request.getNewStatus());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    @GetMapping("/my-tasks")
    public ResponseEntity<?> getMyTasks() {
        String loggedInUserEmail = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            return ResponseEntity.ok(taskService.getTasksForUser(loggedInUserEmail));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}