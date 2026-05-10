package com.ems.controller;

import com.ems.dto.ApiResponse;
import com.ems.dto.EmployeeDTO;
import com.ems.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Employee Management.
 *
 * Base URL : /api/employees
 *
 * ┌─────────────────────────────────────────────────────────────┐
 * │  Method   │  URL                        │  Description       │
 * ├─────────────────────────────────────────────────────────────┤
 * │  POST     │  /                          │  Create employee   │
 * │  GET      │  /                          │  Get all           │
 * │  GET      │  /{id}                      │  Get by DB id      │
 * │  GET      │  /emp/{employeeId}          │  Get by EMP id     │
 * │  PUT      │  /{id}                      │  Update employee   │
 * │  DELETE   │  /{id}                      │  Delete employee   │
 * │  GET      │  /search?keyword=           │  Keyword search    │
 * │  GET      │  /filter                    │  Combined filter   │
 * │  GET      │  /department/{dept}         │  By department     │
 * │  GET      │  /departments               │  All dept names    │
 * │  GET      │  /stats                     │  Count by dept     │
 * └─────────────────────────────────────────────────────────────┘
 */
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class EmployeeController {

    private final EmployeeService employeeService;

    // ══════════════════════════════════════════════════════
    // CREATE — POST /employees
    // ══════════════════════════════════════════════════════

    /**
     * Add a new employee.
     *
     * Request body: EmployeeDTO (all required fields)
     * Response    : 201 Created with the saved employee
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO) {

        log.info("POST /employees — creating employee: {}", employeeDTO.getEmployeeId());

        EmployeeDTO created = employeeService.createEmployee(employeeDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", created));
    }

    // ══════════════════════════════════════════════════════
    // READ ALL — GET /employees
    // ══════════════════════════════════════════════════════

    /**
     * Retrieve all employees.
     *
     * Response: 200 OK with list of all employee records
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> getAllEmployees() {
        log.info("GET /employees — fetching all employees");

        List<EmployeeDTO> employees = employeeService.getAllEmployees();

        return ResponseEntity.ok(
                ApiResponse.success("Employees retrieved successfully", employees));
    }

    // ══════════════════════════════════════════════════════
    // READ ONE BY DB ID — GET /employees/{id}
    // ══════════════════════════════════════════════════════

    /**
     * Retrieve a single employee by their database primary key.
     *
     * @param id  database auto-generated ID
     * Response: 200 OK or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployeeById(
            @PathVariable Long id) {

        log.info("GET /employees/{} — fetching by DB id", id);

        EmployeeDTO employee = employeeService.getEmployeeById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Employee retrieved successfully", employee));
    }

    // ══════════════════════════════════════════════════════
    // READ ONE BY EMPLOYEE ID — GET /employees/emp/{employeeId}
    // ══════════════════════════════════════════════════════

    /**
     * Retrieve a single employee by their business Employee ID (e.g., EMP001).
     * Used by the Update form to pre-fill data.
     */
    @GetMapping("/emp/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployeeByEmployeeId(
            @PathVariable String employeeId) {

        log.info("GET /employees/emp/{} — fetching by employeeId", employeeId);

        EmployeeDTO employee = employeeService.getEmployeeByEmployeeId(employeeId);

        return ResponseEntity.ok(
                ApiResponse.success("Employee retrieved successfully", employee));
    }

    // ══════════════════════════════════════════════════════
    // UPDATE — PUT /employees/{id}
    // ══════════════════════════════════════════════════════

    /**
     * Update an existing employee's details.
     *
     * @param id  database ID of the employee to update
     * Request body: Updated EmployeeDTO fields
     * Response    : 200 OK with updated employee
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) {

        log.info("PUT /employees/{} — updating employee", id);

        EmployeeDTO updated = employeeService.updateEmployee(id, employeeDTO);

        return ResponseEntity.ok(
                ApiResponse.success("Employee updated successfully", updated));
    }

    // ══════════════════════════════════════════════════════
    // DELETE — DELETE /employees/{id}
    // ══════════════════════════════════════════════════════

    /**
     * Delete an employee record by database ID.
     *
     * @param id  database ID
     * Response: 200 OK with confirmation message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /employees/{} — deleting employee", id);

        employeeService.deleteEmployee(id);

        return ResponseEntity.ok(
                ApiResponse.success("Employee deleted successfully", null));
    }

    // ══════════════════════════════════════════════════════
    // SEARCH — GET /employees/search?keyword=alice
    // ══════════════════════════════════════════════════════

    /**
     * Search employees by keyword across multiple fields.
     *
     * @param keyword  search term (name, email, ID, department, designation)
     * Response: 200 OK with matching employees
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> searchEmployees(
            @RequestParam String keyword) {

        log.info("GET /employees/search?keyword={}", keyword);

        List<EmployeeDTO> results = employeeService.searchEmployees(keyword);

        return ResponseEntity.ok(
                ApiResponse.success(results.size() + " employee(s) found", results));
    }

    // ══════════════════════════════════════════════════════
    // COMBINED FILTER — GET /employees/filter
    // ══════════════════════════════════════════════════════

    /**
     * Apply combined filters. All params are optional.
     *
     * Query params:
     *   keyword    - text search
     *   department - department name
     *   minSalary  - minimum salary
     *   maxSalary  - maximum salary
     *   startDate  - joining date from (yyyy-MM-dd)
     *   endDate    - joining date to   (yyyy-MM-dd)
     */
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> filterEmployees(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        log.info("GET /employees/filter — keyword={}, dept={}", keyword, department);

        List<EmployeeDTO> results = employeeService.filterEmployees(
                keyword, department, minSalary, maxSalary, startDate, endDate);

        return ResponseEntity.ok(
                ApiResponse.success(results.size() + " employee(s) matched", results));
    }

    // ══════════════════════════════════════════════════════
    // BY DEPARTMENT — GET /employees/department/{dept}
    // ══════════════════════════════════════════════════════

    @GetMapping("/department/{department}")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> getByDepartment(
            @PathVariable String department) {

        List<EmployeeDTO> employees = employeeService.getEmployeesByDepartment(department);

        return ResponseEntity.ok(
                ApiResponse.success("Employees in department '" + department + "'", employees));
    }

    // ══════════════════════════════════════════════════════
    // DEPARTMENTS LIST — GET /employees/departments
    // ══════════════════════════════════════════════════════

    /**
     * Get a distinct list of all department names.
     * Used by the React frontend to populate the department dropdown.
     */
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<String>>> getAllDepartments() {
        List<String> departments = employeeService.getAllDepartments();
        return ResponseEntity.ok(
                ApiResponse.success("Departments retrieved", departments));
    }

    // ══════════════════════════════════════════════════════
    // STATS — GET /employees/stats
    // ══════════════════════════════════════════════════════

    /**
     * Returns dashboard statistics:
     *   - total: total number of employees
     *   - byDepartment: count per department
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = Map.of(
                "total",        employeeService.getTotalEmployeeCount(),
                "byDepartment", employeeService.getEmployeeCountByDepartment()
        );
        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved", stats));
    }
}
