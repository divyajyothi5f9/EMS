package com.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Employee Management System - Spring Boot Application
 *
 * Entry point for the EMS REST API backend.
 * Provides CRUD operations for employee records.
 *
 * @author EMS Team
 * @version 1.0.0
 */
@SpringBootApplication
public class EmployeeManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementSystemApplication.class, args);
    }
}
