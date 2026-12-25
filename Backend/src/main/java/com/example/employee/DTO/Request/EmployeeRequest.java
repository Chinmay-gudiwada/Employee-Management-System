package com.example.employee.DTO.Request;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@Slf4j
public class EmployeeRequest {
    @NotBlank(message="Name is required")
    private String name;
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a email")
    private String email;
    @NotBlank(message = "Department is required")
    private String department;
    @NotBlank(message = "Designation is required")
    private String designation;
    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than zero ")
    private BigDecimal salary;
    @NotBlank(message = "Initial password is required")
@Size(min = 8, message = "Password must contain at least 8 characters")
private String initialPassword;
    
}

