package com.example.employee.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor

public class ProfileResponse {
    private String name;
    private String email;
    private String role;
}