package com.ems;

import com.ems.dto.EmployeeDTO;
import com.ems.exception.DuplicateEmployeeException;
import com.ems.exception.EmployeeNotFoundException;
import com.ems.model.Employee;
import com.ems.repository.EmployeeRepository;
import com.ems.service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeServiceImpl.
 *
 * Uses Mockito to mock the repository layer so tests
 * run without a real database connection.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee sampleEmployee;
    private EmployeeDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleEmployee = Employee.builder()
                .id(1L)
                .employeeId("EMP001")
                .name("Alice Roy")
                .email("alice@company.com")
                .phone("9876543210")
                .department("Technology")
                .designation("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 6, 1))
                .build();

        sampleDTO = EmployeeDTO.builder()
                .employeeId("EMP001")
                .name("Alice Roy")
                .email("alice@company.com")
                .phone("9876543210")
                .department("Technology")
                .designation("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 6, 1))
                .build();
    }

    // ── CREATE ─────────────────────────────────────────────

    @Test
    void createEmployee_Success() {
        when(employeeRepository.existsByEmployeeId("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmail("alice@company.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        EmployeeDTO result = employeeService.createEmployee(sampleDTO);

        assertThat(result).isNotNull();
        assertThat(result.getEmployeeId()).isEqualTo("EMP001");
        assertThat(result.getName()).isEqualTo("Alice Roy");

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_DuplicateEmployeeId_ThrowsException() {
        when(employeeRepository.existsByEmployeeId("EMP001")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(sampleDTO))
                .isInstanceOf(DuplicateEmployeeException.class)
                .hasMessageContaining("EMP001");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(employeeRepository.existsByEmployeeId("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmail("alice@company.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(sampleDTO))
                .isInstanceOf(DuplicateEmployeeException.class)
                .hasMessageContaining("alice@company.com");
    }

    // ── READ ───────────────────────────────────────────────

    @Test
    void getEmployeeById_Found() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllEmployees_ReturnsList() {
        when(employeeRepository.findAll()).thenReturn(List.of(sampleEmployee));

        List<EmployeeDTO> results = employeeService.getAllEmployees();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getEmployeeId()).isEqualTo("EMP001");
    }

    // ── UPDATE ─────────────────────────────────────────────

    @Test
    void updateEmployee_Success() {
        sampleDTO.setName("Alice R. Roy");
        sampleDTO.setSalary(new BigDecimal("85000.00"));

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.existsByEmailAndIdNot(anyString(), anyLong())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        EmployeeDTO result = employeeService.updateEmployee(1L, sampleDTO);

        assertThat(result).isNotNull();
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void updateEmployee_NotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.updateEmployee(99L, sampleDTO))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    // ── DELETE ─────────────────────────────────────────────

    @Test
    void deleteEmployee_Success() {
        when(employeeRepository.existsById(1L)).thenReturn(true);
        doNothing().when(employeeRepository).deleteById(1L);

        assertThatCode(() -> employeeService.deleteEmployee(1L))
                .doesNotThrowAnyException();

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void deleteEmployee_NotFound_ThrowsException() {
        when(employeeRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── FILTER ─────────────────────────────────────────────

    @Test
    void getEmployeesByDepartment_ReturnsList() {
        when(employeeRepository.findByDepartmentIgnoreCase("Technology"))
                .thenReturn(List.of(sampleEmployee));

        List<EmployeeDTO> results = employeeService.getEmployeesByDepartment("Technology");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getDepartment()).isEqualTo("Technology");
    }

    @Test
    void getEmployeesBySalaryRange_InvalidRange_ThrowsException() {
        assertThatThrownBy(() -> employeeService.getEmployeesBySalaryRange(
                new BigDecimal("90000"), new BigDecimal("50000")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Minimum salary cannot exceed maximum salary");
    }

    @Test
    void getTotalEmployeeCount_ReturnsCount() {
        when(employeeRepository.count()).thenReturn(5L);

        long count = employeeService.getTotalEmployeeCount();

        assertThat(count).isEqualTo(5L);
    }
}
