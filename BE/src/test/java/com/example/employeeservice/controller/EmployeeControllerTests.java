package com.example.employeeservice.controller;

import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.service.EmployeeService;
import com.example.employeeservice.service.PdfReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EmployeeController.class)
class EmployeeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private PdfReportService pdfReportService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    private EmployeeRequest request;
    private Employee savedEmployee;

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

        savedEmployee = Employee.builder()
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
    void createEmployee_Success_Returns201Created() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class))).thenReturn(savedEmployee);

        mockMvc.perform(post("/api/v1/employees/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.employeeCode").value("EMP101"))
                .andExpect(jsonPath("$.employeeNameEnglish").value("John Doe"));

        verify(employeeService, times(1)).createEmployee(any(EmployeeRequest.class));
    }

    @Test
    void createEmployee_DuplicateCode_Returns409Conflict() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenThrow(new IllegalArgumentException("Employee with code 'EMP101' already exists."));

        mockMvc.perform(post("/api/v1/employees/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Employee with code 'EMP101' already exists."));

        verify(employeeService, times(1)).createEmployee(any(EmployeeRequest.class));
    }

    @Test
    void createEmployee_InternalException_Returns500InternalServerError() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenThrow(new RuntimeException("Service down"));

        mockMvc.perform(post("/api/v1/employees/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred: Service down"));

        verify(employeeService, times(1)).createEmployee(any(EmployeeRequest.class));
    }

    @Test
    void getEmployeeById_Success_Returns200OK() throws Exception {
        UUID id = savedEmployee.getId();
        when(employeeService.getEmployeeById(id)).thenReturn(savedEmployee);

        mockMvc.perform(get("/api/v1/employees/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.employeeCode").value("EMP101"));

        verify(employeeService, times(1)).getEmployeeById(id);
    }

    @Test
    void getEmployeeById_NotFound_Returns404NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(employeeService.getEmployeeById(id)).thenThrow(new IllegalArgumentException("Employee not found with ID: " + id));

        mockMvc.perform(get("/api/v1/employees/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Employee not found with ID: " + id));

        verify(employeeService, times(1)).getEmployeeById(id);
    }

    @Test
    void getEmployeeByCode_Success_Returns200OK() throws Exception {
        when(employeeService.getEmployeeByCode("EMP101")).thenReturn(savedEmployee);

        mockMvc.perform(get("/api/v1/employees/code/EMP101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeCode").value("EMP101"));

        verify(employeeService, times(1)).getEmployeeByCode("EMP101");
    }

    @Test
    void getAllEmployeesList_Success_Returns200OK() throws Exception {
        when(employeeService.getAllEmployeesList()).thenReturn(Collections.singletonList(savedEmployee));

        mockMvc.perform(get("/api/v1/employees/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].employeeCode").value("EMP101"));

        verify(employeeService, times(1)).getAllEmployeesList();
    }

    @Test
    void updateEmployee_Success_Returns200OK() throws Exception {
        UUID id = savedEmployee.getId();
        when(employeeService.updateEmployee(eq(id), any(EmployeeRequest.class))).thenReturn(savedEmployee);

        mockMvc.perform(put("/api/v1/employees/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.employeeCode").value("EMP101"));

        verify(employeeService, times(1)).updateEmployee(eq(id), any(EmployeeRequest.class));
    }

    @Test
    void updateEmployee_NotFound_Returns404NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(employeeService.updateEmployee(eq(id), any(EmployeeRequest.class)))
                .thenThrow(new IllegalArgumentException("Employee not found with ID: " + id));

        mockMvc.perform(put("/api/v1/employees/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with ID: " + id));

        verify(employeeService, times(1)).updateEmployee(eq(id), any(EmployeeRequest.class));
    }

    @Test
    void updateEmployee_Conflict_Returns409Conflict() throws Exception {
        UUID id = savedEmployee.getId();
        when(employeeService.updateEmployee(eq(id), any(EmployeeRequest.class)))
                .thenThrow(new IllegalArgumentException("Employee with code 'EMP101' already exists."));

        mockMvc.perform(put("/api/v1/employees/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Employee with code 'EMP101' already exists."));

        verify(employeeService, times(1)).updateEmployee(eq(id), any(EmployeeRequest.class));
    }

    @Test
    void downloadEmployeeReport_Success_Returns200OK() throws Exception {
        UUID id = savedEmployee.getId();
        byte[] pdfBytes = "Dummy PDF content".getBytes();
        when(pdfReportService.generateEmployeeReport(id)).thenReturn(pdfBytes);
        when(employeeService.getEmployeeById(id)).thenReturn(savedEmployee);

        mockMvc.perform(get("/api/v1/employees/" + id + "/report"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"Service_Record_Report_EMP101.pdf\""))
                .andExpect(content().bytes(pdfBytes));

        verify(pdfReportService, times(1)).generateEmployeeReport(id);
        verify(employeeService, times(1)).getEmployeeById(id);
    }
}
