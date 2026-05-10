package com.ems.repository;

import com.ems.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Employee entity.
 *
 * Extends JpaRepository to inherit standard CRUD methods:
 *   save(), findById(), findAll(), deleteById(), count(), etc.
 *
 * Custom query methods follow Spring Data JPA naming conventions.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ── Lookup by unique fields ────────────────────────────

    Optional<Employee> findByEmployeeId(String employeeId);

    Optional<Employee> findByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    // ── Filtering queries ──────────────────────────────────

    List<Employee> findByDepartmentIgnoreCase(String department);

    List<Employee> findByDesignationIgnoreCase(String designation);

    List<Employee> findBySalaryBetween(BigDecimal minSalary, BigDecimal maxSalary);

    List<Employee> findByDateOfJoiningBetween(LocalDate startDate, LocalDate endDate);

    // ── Search query (name, email, employeeId, department) ─

    @Query("""
        SELECT e FROM Employee e
        WHERE LOWER(e.name)        LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.email)       LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.employeeId)  LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.department)  LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.designation) LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    // ── Combined filter ─────────────────────────────────────

    @Query("""
        SELECT e FROM Employee e
        WHERE (:department IS NULL OR LOWER(e.department) = LOWER(:department))
          AND (:minSalary  IS NULL OR e.salary >= :minSalary)
          AND (:maxSalary  IS NULL OR e.salary <= :maxSalary)
          AND (:startDate  IS NULL OR e.dateOfJoining >= :startDate)
          AND (:endDate    IS NULL OR e.dateOfJoining <= :endDate)
        ORDER BY e.name ASC
        """)
    List<Employee> findWithFilters(
            @Param("department") String department,
            @Param("minSalary")  BigDecimal minSalary,
            @Param("maxSalary")  BigDecimal maxSalary,
            @Param("startDate")  LocalDate startDate,
            @Param("endDate")    LocalDate endDate
    );

    // ── Department list (for dropdown) ─────────────────────

    @Query("SELECT DISTINCT e.department FROM Employee e ORDER BY e.department")
    List<String> findAllDepartments();

    // ── Count by department ────────────────────────────────

    @Query("SELECT e.department, COUNT(e) FROM Employee e GROUP BY e.department")
    List<Object[]> countByDepartment();
}
