package com.ali.employeePerformanceTracker.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String roleName; // e.g., "ROLE_EMPLOYEE" or "ROLE_MANAGER"
}