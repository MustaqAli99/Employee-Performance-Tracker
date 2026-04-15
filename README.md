Employee Performance & Task Tracker (Full-Stack)
A secure, full-stack enterprise web application designed to manage employee tasks, track daily work hours, and calculate real-time productivity scores. Built with a Java Spring Boot RESTful API and a Vanilla JavaScript frontend.
Live Features
Role-Based Access Control (RBAC): Distinct dashboards and permissions for ROLE_MANAGER and ROLE_EMPLOYEE.

Stateless Security: Fully secured API using JSON Web Tokens (JWT) and BCrypt password encryption.

Task Management Engine: Managers can assign tasks with priority levels (HIGH, MEDIUM, LOW) and strict deadlines.

Time Tracking: Employees can log daily hours and update task statuses dynamically.

Dynamic Performance Algorithm: A custom backend algorithm calculates real-time employee productivity scores based on completed tasks, task priority weights, and late-submission penalties.

Responsive UI: Clean, modern, and lightweight frontend built entirely without heavy frameworks.

Tech Stack
Backend System

Java 17+

Spring Boot 3 (Web, Security, Data JPA)

JSON Web Tokens (io.jsonwebtoken) for stateless authentication.

Maven for dependency management.

Database Layer

MySQL (Relational Database)

Hibernate / Spring Data JPA for ORM and automated schema generation.

Frontend UI

HTML5 & CSS3 (Custom styling, CSS Grid/Flexbox)

Vanilla JavaScript (ES6)

Fetch API for asynchronous backend communication.

Browser LocalStorage for secure session management.
System Architecture Highlights
Data Transfer Objects (DTOs): Implemented to separate database entities from API payloads, preventing sensitive data leaks (e.g., hiding password hashes using @JsonIgnore).

CORS Configuration: Configured Spring Security to safely allow cross-origin resource sharing between the frontend and backend servers.

RESTful Principles: Clean, semantic API endpoint design following standard HTTP methods (GET, POST, PUT).
