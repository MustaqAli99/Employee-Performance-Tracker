package com.ali.employeePerformanceTracker.repository;

import com.ali.employeePerformanceTracker.entity.DailyLog;
import com.ali.employeePerformanceTracker.entity.Task;
import com.ali.employeePerformanceTracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {

    // Fetch all time logs submitted by a specific employee
    List<DailyLog> findByUser(User user);

    // Fetch all time logs logged against a specific task
    List<DailyLog> findByTask(Task task);
}