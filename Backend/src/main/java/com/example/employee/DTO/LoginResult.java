
package com.example.employee.DTO;

import com.example.employee.DTO.Response.LoginResponse;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResult {

    private LoginResponse loginResponse;
    private String refreshToken;

}