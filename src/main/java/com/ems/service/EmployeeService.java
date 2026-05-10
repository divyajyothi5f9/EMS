package com.ems.service;

import com.ems.dto.EmployeeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service interface defining all business operations for employees.
 */
public interface EmployeeService {

    // ── CRUD Operations ────────────────────────────────────

    /** Create a new employee record. */
    EmployeeDTO createEmployee(EmployeeDTO dto);

    /** Retrieve a single employee by their database ID. */
    EmployeeDTO getEmployeeById(Long id);

    /** Retrieve a single employee by their business Employee ID (e.g., EMP001). */
    EmployeeDTO getEmployeeByEmployeeId(String employeeId);

    /** Retrieve all employee records. */
    List<EmployeeDTO> getAllEmployees();

    /** Update an existing employee's details by database ID. */
    EmployeeDTO updateEmployee(Long id, EmployeeDTO dto);

    /** Delete an employee by database ID. */
    void deleteEmployee(Long id);

    // ── Search & Filter Operations ─────────────────────────

    /** Full-text search across name, email, ID, department, and designation. */
    List<EmployeeDTO> searchEmployees(String keyword);

    /** Filter employees by department. */
    List<EmployeeDTO> getEmployeesByDepartment(String department);

    /** Filter employees within a salary range. */
    List<EmployeeDTO> getEmployeesBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary);

    /** Filter employees by date-of-joining range. */
    List<EmployeeDTO> getEmployeesByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Combined filter — any parameter can be null to be ignored.
     *
     * @param keyword    keyword to search across all text fields
     * @param department department name filter
     * @param minSalary  lower salary bound (inclusive)
     * @param maxSalary  upper salary bound (inclusive)
     * @param startDate  lower date-of-joining bound (inclusive)
     * @param endDate    upper date-of-joining bound (inclusive)
     */
    List<EmployeeDTO> filterEmployees(
            String keyword,
            String department,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            LocalDate startDate,
            LocalDate endDate
    );

    // ── Utility ─────────────────────────────────────────────

    /** Returns distinct department names (for dropdown population). */
    List<String> getAllDepartments();

    /** Returns employee count grouped by department. */
    Map<String, Long> getEmployeeCountByDepartment();

    /** Returns total number of employees in the system. */
    long getTotalEmployeeCount();
}
