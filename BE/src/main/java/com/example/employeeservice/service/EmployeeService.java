package com.example.employeeservice.service;

import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional
    public Employee createEmployee(EmployeeRequest request) {
        log.info("Processing request to create employee with code: {}", request.getEmployeeCode());

        // Business Rule: Validate unique employee code
        if (employeeRepository.existsByEmployeeCode(request.getEmployeeCode().trim())) {
            log.warn("Employee creation failed. Code already exists: {}", request.getEmployeeCode());
            throw new IllegalArgumentException("Employee with code '" + request.getEmployeeCode() + "' already exists.");
        }

        // Map DTO to Entity directly
        Employee employee = Employee.builder()
                .employeeCode(request.getEmployeeCode().trim())
                .employeeNameEnglish(request.getEmployeeNameEnglish().trim())
                .employeeNameTamil(request.getEmployeeNameTamil().trim())
                .designation(request.getDesignation().trim())
                .department(request.getDepartment().trim())
                .dateOfJoining(request.getDateOfJoining())
                .mobileNumber(request.getMobileNumber() != null ? request.getMobileNumber().trim() : null)
                .email(request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null)
                .remarks(request.getRemarks() != null ? request.getRemarks().trim() : null)
                .appointmentOrderPath(request.getAppointmentOrderPath() != null ? request.getAppointmentOrderPath().trim() : null)
                .build();

        // Save to database
        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Successfully created employee with ID: {} and code: {}", savedEmployee.getId(), savedEmployee.getEmployeeCode());

        return savedEmployee;
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(UUID id) {
        log.info("Fetching employee with ID: {}", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee not found with ID: {}", id);
                    return new IllegalArgumentException("Employee not found with ID: " + id);
                });
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeByCode(String code) {
        log.info("Fetching employee with code: {}", code);
        return employeeRepository.findByEmployeeCode(code.trim())
                .orElseThrow(() -> {
                    log.warn("Employee not found with code: {}", code);
                    return new IllegalArgumentException("Employee not found with code: " + code);
                });
    }

    @Transactional(readOnly = true)
    public java.util.List<Employee> getAllEmployeesList() {
        log.info("Fetching flat list of all employees");
        return employeeRepository.findAll();
    }

    @Transactional
    public Employee updateEmployee(UUID id, EmployeeRequest request) {
        log.info("Processing request to update employee with ID: {}", id);

        // Find existing employee
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee update failed. Not found with ID: {}", id);
                    return new IllegalArgumentException("Employee not found with ID: " + id);
                });

        // Check if employee code belongs to another record
        String trimmedCode = request.getEmployeeCode().trim();
        employeeRepository.findByEmployeeCode(trimmedCode).ifPresent(otherEmployee -> {
            if (!otherEmployee.getId().equals(id)) {
                log.warn("Employee update failed. Code already in use by ID {}: {}", otherEmployee.getId(), trimmedCode);
                throw new IllegalArgumentException("Employee with code '" + trimmedCode + "' already exists.");
            }
        });

        // Update fields
        existingEmployee.setEmployeeCode(trimmedCode);
        existingEmployee.setEmployeeNameEnglish(request.getEmployeeNameEnglish().trim());
        existingEmployee.setEmployeeNameTamil(request.getEmployeeNameTamil().trim());
        existingEmployee.setDesignation(request.getDesignation().trim());
        existingEmployee.setDepartment(request.getDepartment().trim());
        existingEmployee.setDateOfJoining(request.getDateOfJoining());
        existingEmployee.setMobileNumber(request.getMobileNumber() != null ? request.getMobileNumber().trim() : null);
        existingEmployee.setEmail(request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null);
        existingEmployee.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);
        existingEmployee.setAppointmentOrderPath(request.getAppointmentOrderPath() != null ? request.getAppointmentOrderPath().trim() : null);

        Employee saved = employeeRepository.save(existingEmployee);
        log.info("Successfully updated employee with ID: {} and code: {}", saved.getId(), saved.getEmployeeCode());
        return saved;
    }
}
