package com.example.employeeservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {

    @NotBlank(message = "Employee code is required")
    @Size(max = 50, message = "Employee code must not exceed 50 characters")
    private String employeeCode;

    @NotBlank(message = "Employee name in English is required")
    @Size(max = 255, message = "English name must not exceed 255 characters")
    private String employeeNameEnglish;

    @NotBlank(message = "Employee name in Tamil is required")
    @Size(max = 255, message = "Tamil name must not exceed 255 characters")
    private String employeeNameTamil;

    @NotBlank(message = "Designation is required")
    @Size(max = 100, message = "Designation must not exceed 100 characters")
    private String designation;

    @NotBlank(message = "Department is required")
    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @NotNull(message = "Date of joining is required")
    @PastOrPresent(message = "Date of joining must be in the past or present")
    private LocalDate dateOfJoining;

    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")
    private String mobileNumber;

    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(max = 2000, message = "Remarks must not exceed 2000 characters")
    private String remarks;

    @Size(max = 500, message = "Appointment order path must not exceed 500 characters")
    private String appointmentOrderPath;
}
