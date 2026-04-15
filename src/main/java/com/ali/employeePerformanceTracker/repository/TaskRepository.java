package com.ali.employeePerformanceTracker.repository;

import com.ali.employeePerformanceTracker.entity.Task;
import com.ali.employeePerformanceTracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    // Find all tasks assigned TO a specific employee
    List<Task> findByAssignedTo(User user);

    // Find all tasks created BY a specific manager/admin
    List<Task> findByAssignedBy(User user);

    // Find tasks by their status (e.g., "PENDING" or "COMPLETED")
    List<Task> findByStatus(String status);
}