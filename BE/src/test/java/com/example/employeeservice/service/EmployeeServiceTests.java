package com.example.employeeservice.service;

import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTests {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private EmployeeRequest request;
    private Employee employee;

    @BeforeEach
    void setUp() {
        request = EmployeeRequest.builder()
                .employeeCode("EMP101")
                .employeeNameEnglish("John Doe")
                .employeeNameTamil("ஜான் டோ")
                .designation("Software Engineer")
                .department("IT")
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .mobileNumber("9876543210")
                .email("john.doe@example.com")
                .remarks("New Joiner")
                .appointmentOrderPath("/docs/emp101.pdf")
                .build();

        employee = Employee.builder()
                .id(UUID.randomUUID())
                .employeeCode("EMP101")
                .employeeNameEnglish("John Doe")
                .employeeNameTamil("ஜான் டோ")
                .designation("Software Engineer")
                .department("IT")
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .mobileNumber("9876543210")
                .email("john.doe@example.com")
                .remarks("New Joiner")
                .appointmentOrderPath("/docs/emp101.pdf")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createEmployee_Success() {
        // Arrange
        when(employeeRepository.existsByEmployeeCode("EMP101")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        // Act
        Employee result = employeeService.createEmployee(request);

        // Assert
        assertNotNull(result);
        assertEquals("EMP101", result.getEmployeeCode());
        assertEquals("John Doe", result.getEmployeeNameEnglish());
        verify(employeeRepository, times(1)).existsByEmployeeCode("EMP101");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_DuplicateCode_ThrowsException() {
        // Arrange
        when(employeeRepository.existsByEmployeeCode("EMP101")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createEmployee(request);
        });

        assertEquals("Employee with code 'EMP101' already exists.", exception.getMessage());
        verify(employeeRepository, times(1)).existsByEmployeeCode("EMP101");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_Success() {
        UUID id = employee.getId();
        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        Employee result = employeeService.getEmployeeById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(employeeRepository, times(1)).findById(id);
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeeById(id);
        });

        assertEquals("Employee not found with ID: " + id, exception.getMessage());
        verify(employeeRepository, times(1)).findById(id);
    }

    @Test
    void getEmployeeByCode_Success() {
        when(employeeRepository.findByEmployeeCode("EMP101")).thenReturn(Optional.of(employee));

        Employee result = employeeService.getEmployeeByCode("EMP101");

        assertNotNull(result);
        assertEquals("EMP101", result.getEmployeeCode());
        verify(employeeRepository, times(1)).findByEmployeeCode("EMP101");
    }

    @Test
    void getEmployeeByCode_NotFound_ThrowsException() {
        when(employeeRepository.findByEmployeeCode("EMP404")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.getEmployeeByCode("EMP404");
        });

        assertEquals("Employee not found with code: EMP404", exception.getMessage());
        verify(employeeRepository, times(1)).findByEmployeeCode("EMP404");
    }

    @Test
    void getAllEmployeesList_Success() {
        when(employeeRepository.findAll()).thenReturn(Collections.singletonList(employee));

        java.util.List<Employee> result = employeeService.getAllEmployeesList();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("EMP101", result.get(0).getEmployeeCode());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void updateEmployee_Success() {
        UUID id = employee.getId();
        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmployeeCode("EMP101")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        Employee result = employeeService.updateEmployee(id, request);

        assertNotNull(result);
        assertEquals("EMP101", result.getEmployeeCode());
        verify(employeeRepository, times(1)).findById(id);
        verify(employeeRepository, times(1)).findByEmployeeCode("EMP101");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void updateEmployee_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.updateEmployee(id, request);
        });

        assertEquals("Employee not found with ID: " + id, exception.getMessage());
        verify(employeeRepository, times(1)).findById(id);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployee_Conflict_ThrowsException() {
        UUID id = employee.getId();
        Employee otherEmployee = Employee.builder()
                .id(UUID.randomUUID())
                .employeeCode("EMP101")
                .build();

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmployeeCode("EMP101")).thenReturn(Optional.of(otherEmployee));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            employeeService.updateEmployee(id, request);
        });

        assertEquals("Employee with code 'EMP101' already exists.", exception.getMessage());
        verify(employeeRepository, times(1)).findById(id);
        verify(employeeRepository, times(1)).findByEmployeeCode("EMP101");
        verify(employeeRepository, never()).save(any(Employee.class));
    }
}
