package com.ali.employeePerformanceTracker.dto;

import lombok.Data;

@Data
public class DailyLogRequest {
    private Long taskId;
    private String workDescription;
    private Double hoursWorked;
}