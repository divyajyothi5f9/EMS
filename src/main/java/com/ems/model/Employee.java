package com.ems.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee Entity — maps to the 'employees' table in the database.
 *
 * Fields:
 *  - id             : Auto-generated primary key
 *  - employeeId     : Unique business identifier (e.g., EMP001)
 *  - name           : Full name of the employee
 *  - email          : Unique email address
 *  - phone          : 10-digit phone number
 *  - department     : Department the employee belongs to
 *  - designation    : Job title / role
 *  - salary         : Monthly salary (positive numeric)
 *  - dateOfJoining  : Date the employee joined
 *  - createdAt      : Record creation timestamp (auto-set)
 *  - updatedAt      : Record last-update timestamp (auto-set)
 */
@Entity
@Table(
    name = "employees",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "employee_id"),
        @UniqueConstraint(columnNames = "email")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Employee {

    // ── Primary Key ────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Business Identifier ────────────────────────────────
    @Column(name = "employee_id", nullable = false, unique = true, length = 20)
    @NotBlank(message = "Employee ID is required")
    @Size(min = 3, max = 20, message = "Employee ID must be 3–20 characters")
    private String employeeId;

    // ── Personal Details ───────────────────────────────────
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2–100 characters")
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Column(nullable = false, length = 15)
    @NotBlank(message = "Phone is required")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Phone must be exactly 10 digits"
    )
    private String phone;

    // ── Job Details ────────────────────────────────────────
    @Column(nullable = false, length = 50)
    @NotBlank(message = "Department is required")
    private String department;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Designation is required")
    private String designation;

    @Column(nullable = false, precision = 12, scale = 2)
    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be greater than 0")
    private BigDecimal salary;

    @Column(name = "date_of_joining", nullable = false)
    @NotNull(message = "Date of joining is required")
    @PastOrPresent(message = "Date of joining cannot be in the future")
    private LocalDate dateOfJoining;

    // ── Audit Fields ───────────────────────────────────────
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
