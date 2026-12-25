package com.example.employee.Controller;


import java.util.List;

import javax.print.DocFlavor.STRING;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.PutExchange;

import com.example.employee.DTO.LoginResult;
import com.example.employee.DTO.Request.EmployeeRequest;
import com.example.employee.DTO.Request.EmployeeUpdateRequest;
import com.example.employee.DTO.Request.LoginRequest;
import com.example.employee.DTO.Request.RegisterRequest;
import com.example.employee.DTO.Response.EmployeeResponse;
import com.example.employee.DTO.Response.LoginResponse;
import com.example.employee.DTO.Response.ProfileResponse;
import com.example.employee.Entity.RefreshToken;
import com.example.employee.Service.EmployeeService;

import jakarta.validation.Valid;

/**
 * EmployeeController
 */
@RestController
public class EmployeeController {

    private EmployeeService service;

    public EmployeeController(EmployeeService service){
        this.service=service;
    }
    @PostMapping("/employee/register")
    public String register(@RequestBody RegisterRequest object){
        return service.RegisterEmployee(object);

    }
    @PostMapping("/employee/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        LoginResult result= service.LoginEmployee(request);
        if(result.getRefreshToken()==null){
            return ResponseEntity.status(401)
                                  .body(result.getLoginResponse());
        }
        ResponseCookie refreshCookie=ResponseCookie
                      .from("refreshToken",result.getRefreshToken())
                      .httpOnly(true)
                      .secure(false)
                      .path("/employee")
                      .maxAge(7*24*60*60)
                      .sameSite("Lax")
                      .build();
       return  ResponseEntity.ok()
                             .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                             .body(result.getLoginResponse());
    }

@PostMapping("/employee/refresh")
public ResponseEntity<LoginResponse> refresh(
        @CookieValue(name = "refreshToken", required = false)
        String refreshToken) {

    LoginResult result = service.refreshSession(refreshToken);

    ResponseCookie refreshCookie = ResponseCookie
            .from("refreshToken", result.getRefreshToken())
            .httpOnly(true)
            .secure(false)
            .path("/employee")
            .maxAge(7 * 24 * 60 * 60)
            .sameSite("Lax")
            .build();

    return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
            .body(result.getLoginResponse());
}

    @GetMapping("/employee/profile")
    public ProfileResponse getProfile(Authentication authentication){
        return service.getProfile(authentication.getName());
    }
      @GetMapping("/employee/admin/test")
    public String getAdmin(Authentication authentication){
        return "Admin access successful...";
    }
    @PostMapping("/employee/logout")
public ResponseEntity<String> logout(
        @CookieValue(name = "refreshToken", required = false)
        String refreshToken) {

    service.logout(refreshToken);

    ResponseCookie deleteCookie = ResponseCookie
            .from("refreshToken", "")
            .httpOnly(true)
            .secure(false)
            .path("/employee")
            .maxAge(0)
            .sameSite("Lax")
            .build();

    return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
            .body("Logout successful");
}
    @PostMapping("/employee")
    public ResponseEntity<String> createEmployee(@Valid @RequestBody EmployeeRequest request){
        service.createEmployee(request);
        return  ResponseEntity.status(HttpStatus.CREATED).body("Employee Created Successfully");

    }
    @GetMapping("/employee")
    public ResponseEntity<List<EmployeeResponse>> getEmployee(){
        List<EmployeeResponse> res= service.getEmployee();
        return ResponseEntity.ok(res);
    }
     @DeleteMapping("/employee/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id){
        service.deleteEmployee(id);
        return ResponseEntity.ok("Employee deleted");
    }
    @PutMapping("/employee/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request){
        service.updateEmployee(id,request);
        return ResponseEntity.ok("Employee Updated");
    }
}