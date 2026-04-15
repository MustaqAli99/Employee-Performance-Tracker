package com.ali.employeePerformanceTracker.service;

import com.ali.employeePerformanceTracker.dto.DailyLogRequest;
import com.ali.employeePerformanceTracker.entity.DailyLog;
import com.ali.employeePerformanceTracker.entity.Task;
import com.ali.employeePerformanceTracker.entity.User;
import com.ali.employeePerformanceTracker.repository.DailyLogRepository;
import com.ali.employeePerformanceTracker.repository.TaskRepository;
import com.ali.employeePerformanceTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DailyLogService {

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    public DailyLog addLog(DailyLogRequest request, String employeeEmail) {
        
        // 1. Find the Employee
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // 2. Find the Task
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found with ID: " + request.getTaskId()));

        // 3. Security Check: Is this task assigned to this employee?
        if (!task.getAssignedTo().getEmail().equals(employeeEmail)) {
            throw new RuntimeException("Unauthorized: You can only log hours for your own tasks.");
        }

        // 4. Create and map the new log
        DailyLog log = new DailyLog();
        log.setUser(employee);
        log.setTask(task);
        log.setWorkDescription(request.getWorkDescription());
        log.setHoursWorked(request.getHoursWorked());
        log.setDate(LocalDate.now()); // Automatically stamp today's date

        // 5. Save to database
        return dailyLogRepository.save(log);
    }
}