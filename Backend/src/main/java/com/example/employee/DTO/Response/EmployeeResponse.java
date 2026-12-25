package com.example.employee.DTO.Response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeResponse {
  
     private Long id;
    private String name;
    private String email;
    private String department;
    private String designation;
     private BigDecimal salary;
   
}