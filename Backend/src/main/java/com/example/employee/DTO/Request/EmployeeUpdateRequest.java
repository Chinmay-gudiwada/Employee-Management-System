package com.example.employee.DTO.Request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeUpdateRequest {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(
    regexp = "^[a-zA-Z ]+$",
    message = "Department should contain only letters and spaces"
)
    private String department;

    @NotBlank
    @Pattern(
    regexp = "^[a-zA-Z ]+$",
    message = "Designation should contain only letters and spaces"
)
    private String designation;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal salary;

}