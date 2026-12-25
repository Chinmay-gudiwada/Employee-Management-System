package com.example.employee.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.employee.DTO.LoginResult;
import com.example.employee.DTO.Request.EmployeeRequest;
import com.example.employee.DTO.Request.EmployeeUpdateRequest;
import com.example.employee.DTO.Request.LoginRequest;
import com.example.employee.DTO.Request.RegisterRequest;
import com.example.employee.DTO.Response.EmployeeResponse;
import com.example.employee.DTO.Response.LoginResponse;
import com.example.employee.DTO.Response.ProfileResponse;
import com.example.employee.Entity.EmployeeEntity;
import com.example.employee.Exception.EmployeeNotFoundException;
import com.example.employee.Repository.EmployeeRepository;
import com.example.employee.Security.JwtService;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTests {
    @Mock
    private EmployeeRepository repo;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private EmployeeService service;

    @Test
    void  registerEmployee_ShouldSuccessfully(){
        RegisterRequest request=new RegisterRequest();
        request.setName("chinmay");
        request.setEmail("chinmay@gmail.com");
        request.setPassword("Chinmay@123");
        when(repo.findByEmail("chinmay@gmail.com"))
                .thenReturn(Optional.empty());
                
        when(encoder.encode("Chinmay@123"))
                    .thenReturn("hashedPassword");
        String result=service.RegisterEmployee(request);
        assertEquals("Registration Successful...", result);
        ArgumentCaptor<EmployeeEntity> captor=ArgumentCaptor.forClass(EmployeeEntity.class);
        verify(repo).save(captor.capture());
        EmployeeEntity saved=captor.getValue();
        verify(encoder).encode("Chinmay@123");

        assertEquals("chinmay", saved.getName());
        assertEquals("chinmay@gmail.com", saved.getEmail());
        assertEquals("USER", saved.getRole());
    }

    @Test
void registerEmployee_ShouldThrowException_WhenEmailAlreadyExists() {

    // Arrange
    RegisterRequest request = new RegisterRequest();
    request.setName("chinmay");
    request.setEmail("chinmay@gmail.com");
    request.setPassword("Chinmay@123");

    EmployeeEntity existingEmployee = new EmployeeEntity();

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.of(existingEmployee));

    // Act + Assert
    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.RegisterEmployee(request)
    );

    assertEquals("Email already Exists", exception.getMessage());

    verify(repo, never()).save(any(EmployeeEntity.class));
    verify(encoder, never()).encode(anyString());
}

@Test
void loginEmployee_ShouldLoginSuccessfully(){
    LoginRequest request=new LoginRequest();
    request.setEmail("chinmay@gmail.com");
    request.setPassword("Chinmay@123");
    EmployeeEntity employee=new EmployeeEntity(
          "chinmay",
          "chinmay@gmail.com",
          "encodedPassword"
    );
    employee.setRole("USER");
    when(repo.findByEmail("chinmay@gmail.com"))
             .thenReturn(Optional.of(employee));
    when(encoder.matches("Chinmay@123", "encodedPassword"))
              .thenReturn(true);
    
    when(jwtService.generateToken("chinmay@gmail.com", "USER"))
            .thenReturn("accessToken123");

    when(refreshTokenService.createRefreshToken(employee))
            .thenReturn("refreshToken123");
    LoginResult result=service.LoginEmployee(request);
    LoginResponse response=result.getLoginResponse();
    assertEquals("chinmay", response.getName());
    assertEquals("chinmay@gmail.com", response.getEmail());
    assertEquals("Login Successful..", response.getMessage());
    assertEquals("accessToken123", response.getToken());
    assertEquals("refreshToken123", result.getRefreshToken());
    verify(encoder).matches("Chinmay@123", "encodedPassword");
    verify(jwtService).generateToken("chinmay@gmail.com", "USER");
    verify(refreshTokenService).createRefreshToken(employee);


}
@Test
void loginEmployee_ShouldFail_WhenPasswordIsIncorrect(){
    LoginRequest request=new LoginRequest();
    request.setEmail("chinmay@gmail.com");
    request.setPassword("WrongPassword@123");
    EmployeeEntity entity=new EmployeeEntity(
        "chinmay",
        "chinmay@gmail.com",
        "encodedPassword"
    );
    entity.setRole("USER");
    when(repo.findByEmail("chinmay@gmail.com"))
             .thenReturn(Optional.of(entity));
    when(encoder.matches("WrongPassword@123", "encodedPassword"))
              .thenReturn(false);
    LoginResult result=service.LoginEmployee(request);
    LoginResponse response=result.getLoginResponse();
    assertEquals("Invalid Credentials", response.getMessage());
    assertEquals(null, result.getRefreshToken());
    assertEquals(null, response.getToken());
    verify(encoder).matches("WrongPassword@123", "encodedPassword");
    verify(jwtService,never()).generateToken(anyString(),anyString() );
    verify(refreshTokenService,never()).createRefreshToken(any(EmployeeEntity.class));
}

@Test
void getProfile_ShouldReturnEmployeeProfile() {

    // Arrange
    EmployeeEntity employee = new EmployeeEntity(
            "chinmay",
            "chinmay@gmail.com",
            "encodedPassword"
    );
    employee.setRole("USER");

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.of(employee));

    // Act
    ProfileResponse result = service.getProfile("chinmay@gmail.com");

    // Assert
    assertEquals("chinmay", result.getName());
    assertEquals("chinmay@gmail.com", result.getEmail());
    assertEquals("USER", result.getRole());

    verify(repo).findByEmail("chinmay@gmail.com");
}
@Test
void getProfile_ShouldThrowException_WhenEmployeeNotFound() {

    when(repo.findByEmail("unknown@gmail.com"))
            .thenReturn(Optional.empty());

    assertThrows(EmployeeNotFoundException.class,
            () -> service.getProfile("unknown@gmail.com"));
}
@Test
void refreshSession_ShouldReturnNewAccessToken() {

    RefreshTokenService.RotationResult rotation =
            new RefreshTokenService.RotationResult(
                    "newRefreshToken",
                    "chinmay",
                    "chinmay@gmail.com",
                    "USER"
            );

    when(refreshTokenService.rotateRefreshToken("oldRefreshToken"))
            .thenReturn(rotation);

    when(jwtService.generateToken("chinmay@gmail.com", "USER"))
            .thenReturn("newAccessToken");

    LoginResult result = service.refreshSession("oldRefreshToken");

    assertEquals("chinmay", result.getLoginResponse().getName());
    assertEquals("chinmay@gmail.com", result.getLoginResponse().getEmail());
    assertEquals("Token refreshed successfully..",
            result.getLoginResponse().getMessage());
    assertEquals("newAccessToken", result.getLoginResponse().getToken());
    assertEquals("newRefreshToken", result.getRefreshToken());

    verify(refreshTokenService).rotateRefreshToken("oldRefreshToken");
    verify(jwtService).generateToken("chinmay@gmail.com", "USER");
}

@Test
void logout_ShouldRevokeRefreshToken() {

    service.logout("refreshToken123");

    verify(refreshTokenService).revokeRefreshToken("refreshToken123");
}
  
  @Test
void createEmployee_ShouldCreateEmployeeSuccessfully() {

    EmployeeRequest request = new EmployeeRequest(
            "chinmay",
            "chinmay@gmail.com",
            "IT",
            "Developer",
            new BigDecimal("50000"),
            "Password123"
    );

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.empty());

    when(encoder.encode("Password123"))
            .thenReturn("hashedPassword");

    service.createEmployee(request);

    ArgumentCaptor<EmployeeEntity> captor =
            ArgumentCaptor.forClass(EmployeeEntity.class);

    verify(repo).save(captor.capture());

    EmployeeEntity saved = captor.getValue();

    assertEquals("chinmay", saved.getName());
    assertEquals("chinmay@gmail.com", saved.getEmail());
    assertEquals("IT", saved.getDepartment());
    assertEquals("Developer", saved.getDesignation());
    assertEquals(new BigDecimal("50000"), saved.getSalary());
    assertEquals("hashedPassword", saved.getPassword());
    assertEquals("USER", saved.getRole());

    verify(encoder).encode("Password123");
}

@Test
void createEmployee_ShouldThrowException_WhenEmailAlreadyExists() {

    EmployeeRequest request = new EmployeeRequest(
            "chinmay",
            "chinmay@gmail.com",
            "IT",
            "Developer",
            new BigDecimal("50000"),
            "Password123"
    );

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.of(new EmployeeEntity()));

    assertThrows(IllegalArgumentException.class,
            () -> service.createEmployee(request));

    verify(repo, never()).save(any(EmployeeEntity.class));
    verify(encoder, never()).encode(anyString());
}
@Test
void getEmployee_ShouldReturnEmployeeList() {

    EmployeeEntity employee = new EmployeeEntity(
            "chinmay", "chinmay@gmail.com", "password");

    employee.setId(1L);
    employee.setDepartment("IT");
    employee.setDesignation("Developer");
    employee.setSalary(new BigDecimal("50000"));

    when(repo.findAll()).thenReturn(List.of(employee));

    List<EmployeeResponse> result = service.getEmployee();

    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).getId());
    assertEquals("chinmay", result.get(0).getName());
    assertEquals("chinmay@gmail.com", result.get(0).getEmail());
    assertEquals("IT", result.get(0).getDepartment());
    assertEquals("Developer", result.get(0).getDesignation());
    assertEquals(new BigDecimal("50000"), result.get(0).getSalary());

    verify(repo).findAll();
}

@Test
void getEmployee_ShouldReturnEmptyList_WhenNoEmployeesExist() {

    when(repo.findAll()).thenReturn(List.of());

    List<EmployeeResponse> result = service.getEmployee();

    assertNotNull(result);
    assertEquals(0, result.size());
}
@Test
void deleteEmployee_ShouldDeleteEmployeeSuccessfully() {

    EmployeeEntity employee = new EmployeeEntity(
            "chinmay", "chinmay@gmail.com", "password");

    employee.setId(1L);

    when(repo.findById(1L))
            .thenReturn(Optional.of(employee));

    service.deleteEmployee(1L);

    verify(repo).findById(1L);
    verify(repo).delete(employee);
}

@Test
void deleteEmployee_ShouldThrowException_WhenEmployeeNotFound() {

    when(repo.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EmployeeNotFoundException.class,
            () -> service.deleteEmployee(1L));

    verify(repo, never()).delete(any(EmployeeEntity.class));
}

@Test
void updateEmployee_ShouldUpdateEmployeeSuccessfully() {

    EmployeeEntity employee = new EmployeeEntity(
            "chinmay", "chinmay@gmail.com", "password");

    employee.setId(1L);

    EmployeeUpdateRequest request = new EmployeeUpdateRequest(
            "Chinmay Updated",
            "chinmay@gmail.com",
            "Engineering",
            "Senior Developer",
            new BigDecimal("70000")
    );

    when(repo.findById(1L))
            .thenReturn(Optional.of(employee));

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.of(employee));

    service.updateEmployee(1L, request);

    assertEquals("Chinmay Updated", employee.getName());
    assertEquals("chinmay@gmail.com", employee.getEmail());
    assertEquals("Engineering", employee.getDepartment());
    assertEquals("Senior Developer", employee.getDesignation());
    assertEquals(new BigDecimal("70000"), employee.getSalary());

    verify(repo).save(employee);
}

@Test
void updateEmployee_ShouldThrowException_WhenEmployeeNotFound() {

    EmployeeUpdateRequest request = new EmployeeUpdateRequest(
            "Chinmay",
            "chinmay@gmail.com",
            "IT",
            "Developer",
            new BigDecimal("50000")
    );

    when(repo.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EmployeeNotFoundException.class,
            () -> service.updateEmployee(1L, request));

    verify(repo, never()).save(any(EmployeeEntity.class));
}

@Test
void updateEmployee_ShouldThrowException_WhenEmailAlreadyExists() {

    EmployeeEntity employee = new EmployeeEntity(
            "chinmay", "chinmay@gmail.com", "password");
    employee.setId(1L);

    EmployeeEntity anotherEmployee = new EmployeeEntity(
            "other", "other@gmail.com", "password");
    anotherEmployee.setId(2L);

    EmployeeUpdateRequest request = new EmployeeUpdateRequest(
            "chinmay",
            "other@gmail.com",
            "IT",
            "Developer",
            new BigDecimal("50000")
    );

    when(repo.findById(1L))
            .thenReturn(Optional.of(employee));

    when(repo.findByEmail("other@gmail.com"))
            .thenReturn(Optional.of(anotherEmployee));

    assertThrows(IllegalArgumentException.class,
            () -> service.updateEmployee(1L, request));

    verify(repo, never()).save(any(EmployeeEntity.class));
}

@Test
void updateEmployee_ShouldAllowSameEmployeeEmail() {

    EmployeeEntity employee = new EmployeeEntity(
            "chinmay", "chinmay@gmail.com", "password");
    employee.setId(1L);

    EmployeeUpdateRequest request = new EmployeeUpdateRequest(
            "Chinmay Updated",
            "chinmay@gmail.com",
            "IT",
            "Developer",
            new BigDecimal("60000")
    );

    when(repo.findById(1L))
            .thenReturn(Optional.of(employee));

    when(repo.findByEmail("chinmay@gmail.com"))
            .thenReturn(Optional.of(employee));

    service.updateEmployee(1L, request);

    assertEquals("Chinmay Updated", employee.getName());

    verify(repo).save(employee);
}
 
}

