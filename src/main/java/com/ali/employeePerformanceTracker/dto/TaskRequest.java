package com.ali.employeePerformanceTracker.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskRequest {
    private String title;
    private String description;
    private String assignedToEmail; // We use email to easily find the employee
    private String priority;        // e.g., "HIGH", "MEDIUM", "LOW"
    private LocalDateTime deadline;
}