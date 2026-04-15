package com.ali.employeePerformanceTracker.service;

import com.ali.employeePerformanceTracker.dto.TaskRequest;
import com.ali.employeePerformanceTracker.dto.TaskStatusUpdateRequest;
import com.ali.employeePerformanceTracker.entity.Task;
import com.ali.employeePerformanceTracker.entity.User;
import com.ali.employeePerformanceTracker.repository.TaskRepository;
import com.ali.employeePerformanceTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    public Task createTask(TaskRequest request, String managerEmail) {
        
        // 1. Find the Manager (the person logged in)
        User assignedBy = userRepository.findByEmail(managerEmail)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        // 2. Find the Employee (the person receiving the task)
        User assignedTo = userRepository.findByEmail(request.getAssignedToEmail())
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + request.getAssignedToEmail()));

        // 3. Build the Task entity
        Task newTask = new Task();
        newTask.setTitle(request.getTitle());
        newTask.setDescription(request.getDescription());
        newTask.setPriority(request.getPriority());
        newTask.setDeadline(request.getDeadline());
        
        // Connect the specific users to the database relationships!
        newTask.setAssignedBy(assignedBy);
        newTask.setAssignedTo(assignedTo);
        
        // All new tasks start as pending
        newTask.setStatus("PENDING"); 

        // 4. Save to MySQL
        return taskRepository.save(newTask);
    }
 // ... inside TaskService.java ...

    public Task updateTaskStatus(TaskStatusUpdateRequest request, String employeeEmail) {
        
        // 1. Find the specific task in the database
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found with ID: " + request.getTaskId()));

        // 2. Security Check: Does this task actually belong to the person logged in?
        if (!task.getAssignedTo().getEmail().equals(employeeEmail)) {
            throw new RuntimeException("Unauthorized: You can only update tasks assigned to you.");
        }

        // 3. Update the status and save
        task.setStatus(request.getNewStatus());
        return taskRepository.save(task);
    }
    public java.util.List<Task> getTasksForUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().getRoleName().equals("ROLE_MANAGER")) {
            // Managers see tasks they assigned
            return taskRepository.findByAssignedBy(user);
        } else {
            // Employees see tasks assigned to them
            return taskRepository.findByAssignedTo(user);
        }
    }
}