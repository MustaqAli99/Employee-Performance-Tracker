package com.ali.employeePerformanceTracker.repository;

import com.ali.employeePerformanceTracker.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    // Used to find a specific role object to assign to a new user
    Optional<Role> findByRoleName(String roleName);
}