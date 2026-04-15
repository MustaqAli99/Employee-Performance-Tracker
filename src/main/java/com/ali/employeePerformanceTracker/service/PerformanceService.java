package com.ali.employeePerformanceTracker.service;

import com.ali.employeePerformanceTracker.entity.PerformanceMetric;
import com.ali.employeePerformanceTracker.entity.Task;
import com.ali.employeePerformanceTracker.entity.User;
import com.ali.employeePerformanceTracker.repository.PerformanceMetricRepository;
import com.ali.employeePerformanceTracker.repository.TaskRepository;
import com.ali.employeePerformanceTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PerformanceService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PerformanceMetricRepository performanceMetricRepository;

    @Autowired
    private UserRepository userRepository;

    public PerformanceMetric calculateAndGetPerformance(Long userId) {
        
        // 1. Find the user
        User employee = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // 2. Fetch all tasks assigned to this specific employee
        List<Task> allTasks = taskRepository.findByAssignedTo(employee);

        if (allTasks.isEmpty()) {
            throw new RuntimeException("No tasks assigned to this user yet.");
        }

        // 3. Set up our calculation variables
        double totalPossiblePoints = 0;
        double earnedPoints = 0;
        int completedCount = 0;
        int pendingCount = 0;

        // 4. The Algorithm: Loop through every task and calculate
        for (Task task : allTasks) {
            
            // Determine task weight based on priority
            double taskWeight = 1.0; // Default to LOW
            if ("HIGH".equalsIgnoreCase(task.getPriority())) taskWeight = 3.0;
            else if ("MEDIUM".equalsIgnoreCase(task.getPriority())) taskWeight = 2.0;

            totalPossiblePoints += taskWeight;

            // Check completion status
            if ("COMPLETED".equalsIgnoreCase(task.getStatus())) {
                earnedPoints += taskWeight;
                completedCount++;
            } else {
                pendingCount++;
                
                // Late Penalty: If it's not complete and the deadline has passed
                if (task.getDeadline() != null && task.getDeadline().isBefore(LocalDateTime.now())) {
                    earnedPoints -= 0.5; // Deduct half a point for being late
                }
            }
        }

        // 5. Calculate final percentage (preventing negative scores or dividing by zero)
        double finalScore = 0.0;
        if (totalPossiblePoints > 0) {
            finalScore = (Math.max(earnedPoints, 0) / totalPossiblePoints) * 100;
        }

        // 6. Update or Create the Scorecard in the database
        PerformanceMetric metric = performanceMetricRepository.findByUser(employee)
                .orElse(new PerformanceMetric()); // If they don't have a scorecard yet, create one
        
        metric.setUser(employee);
        metric.setTasksCompleted(completedCount);
        metric.setTasksPending(pendingCount);
        metric.setScore(Math.round(finalScore * 100.0) / 100.0); // Round to 2 decimal places

        return performanceMetricRepository.save(metric);
    }
    public java.util.List<PerformanceMetric> getAllTeamMetrics() {
        return performanceMetricRepository.findAll();
    }
}