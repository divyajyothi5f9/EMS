package com.ems.service;

import com.ems.dto.EmployeeDTO;
import com.ems.exception.DuplicateEmployeeException;
import com.ems.exception.EmployeeNotFoundException;
import com.ems.model.Employee;
import com.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of EmployeeService.
 *
 * All business logic, validation, and data-access coordination
 * lives here. Controllers stay thin.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    // ══════════════════════════════════════════════════════
    // CREATE
    // ══════════════════════════════════════════════════════

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        log.info("Creating employee with ID: {}", dto.getEmployeeId());

        // Check duplicate Employee ID
        if (employeeRepository.existsByEmployeeId(dto.getEmployeeId())) {
            throw new DuplicateEmployeeException("Employee ID", dto.getEmployeeId());
        }

        // Check duplicate Email
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateEmployeeException("email", dto.getEmail());
        }

        Employee employee = mapToEntity(dto);
        Employee saved    = employeeRepository.save(employee);

        log.info("Employee created successfully with DB id: {}", saved.getId());
        return mapToDTO(saved);
    }

    // ══════════════════════════════════════════════════════
    // READ
    // ══════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        log.debug("Fetching employee with DB id: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return mapToDTO(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeByEmployeeId(String employeeId) {
        log.debug("Fetching employee with employeeId: {}", employeeId);
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("employeeId", employeeId));
        return mapToDTO(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        log.debug("Fetching all employees");
        return employeeRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════
    // UPDATE
    // ══════════════════════════════════════════════════════

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        log.info("Updating employee with DB id: {}", id);

        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        // If email changed, check it's not taken by another employee
        if (!existing.getEmail().equalsIgnoreCase(dto.getEmail())
                && employeeRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new DuplicateEmployeeException("email", dto.getEmail());
        }

        // Apply updates
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhone(dto.getPhone());
        existing.setDepartment(dto.getDepartment());
        existing.setDesignation(dto.getDesignation());
        existing.setSalary(dto.getSalary());
        existing.setDateOfJoining(dto.getDateOfJoining());

        Employee updated = employeeRepository.save(existing);
        log.info("Employee updated successfully: {}", updated.getEmployeeId());
        return mapToDTO(updated);
    }

    // ══════════════════════════════════════════════════════
    // DELETE
    // ══════════════════════════════════════════════════════

    @Override
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with DB id: {}", id);

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }

        employeeRepository.deleteById(id);
        log.info("Employee with id {} deleted successfully", id);
    }

    // ══════════════════════════════════════════════════════
    // SEARCH & FILTER
    // ══════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchEmployees(String keyword) {
        log.debug("Searching employees with keyword: {}", keyword);
        return employeeRepository.searchByKeyword(keyword)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCase(department)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        if (minSalary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        }
        return employeeRepository.findBySalaryBetween(minSalary, maxSalary)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        return employeeRepository.findByDateOfJoiningBetween(startDate, endDate)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> filterEmployees(
            String keyword,
            String department,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            LocalDate startDate,
            LocalDate endDate) {

        log.debug("Applying combined filter — keyword={}, dept={}, salary={}-{}, dates={} to {}",
                keyword, department, minSalary, maxSalary, startDate, endDate);

        // If keyword is provided, first apply keyword search, then filter further
        List<Employee> results;

        if (keyword != null && !keyword.isBlank()) {
            results = employeeRepository.searchByKeyword(keyword.trim());
        } else {
            results = employeeRepository.findWithFilters(department, minSalary, maxSalary, startDate, endDate);
            return results.stream().map(this::mapToDTO).collect(Collectors.toList());
        }

        // Post-filter keyword results with remaining criteria
        return results.stream()
                .filter(e -> department  == null || e.getDepartment().equalsIgnoreCase(department))
                .filter(e -> minSalary   == null || e.getSalary().compareTo(minSalary) >= 0)
                .filter(e -> maxSalary   == null || e.getSalary().compareTo(maxSalary) <= 0)
                .filter(e -> startDate   == null || !e.getDateOfJoining().isBefore(startDate))
                .filter(e -> endDate     == null || !e.getDateOfJoining().isAfter(endDate))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════
    // UTILITY
    // ══════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return employeeRepository.findAllDepartments();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getEmployeeCountByDepartment() {
        Map<String, Long> result = new HashMap<>();
        employeeRepository.countByDepartment()
                .forEach(row -> result.put((String) row[0], (Long) row[1]));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalEmployeeCount() {
        return employeeRepository.count();
    }

    // ══════════════════════════════════════════════════════
    // MAPPER HELPERS (Entity ↔ DTO)
    // ══════════════════════════════════════════════════════

    private Employee mapToEntity(EmployeeDTO dto) {
        return Employee.builder()
                .employeeId(dto.getEmployeeId())
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .department(dto.getDepartment())
                .designation(dto.getDesignation())
                .salary(dto.getSalary())
                .dateOfJoining(dto.getDateOfJoining())
                .build();
    }

    private EmployeeDTO mapToDTO(Employee e) {
        return EmployeeDTO.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .name(e.getName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .salary(e.getSalary())
                .dateOfJoining(e.getDateOfJoining())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
