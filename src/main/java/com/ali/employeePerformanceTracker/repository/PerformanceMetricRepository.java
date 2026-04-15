package com.ali.employeePerformanceTracker.repository;

import com.ali.employeePerformanceTracker.entity.PerformanceMetric;
import com.ali.employeePerformanceTracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PerformanceMetricRepository extends JpaRepository<PerformanceMetric, Long> {

    // Returns the specific scorecard for an employee
    Optional<PerformanceMetric> findByUser(User user);
}