package com.ali.employeePerformanceTracker.repository;

import com.ali.employeePerformanceTracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Used by Spring Security to load the user during login
    Optional<User> findByEmail(String email);
    
    // Used during registration to prevent duplicate accounts
    boolean existsByEmail(String email); 
}