package com.ali.employeePerformanceTracker.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}