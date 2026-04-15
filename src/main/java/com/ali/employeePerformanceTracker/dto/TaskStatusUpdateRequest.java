package com.ali.employeePerformanceTracker.dto;

import lombok.Data;

@Data
public class TaskStatusUpdateRequest {
    private Long taskId;
    private String newStatus; // e.g., "IN_PROGRESS", "COMPLETED"
}