 package com.example.employee.Service;



import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

import jakarta.transaction.Transactional;

@Service
public class EmployeeService  {
    private final EmployeeRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    public EmployeeService(EmployeeRepository repo,PasswordEncoder encoder,JwtService jwtService,RefreshTokenService refreshTokenService){
        this.repo=repo;
        this.encoder=encoder;
        this.jwtService=jwtService;
        this.refreshTokenService=refreshTokenService;
    }
    public String RegisterEmployee(RegisterRequest object){
        if(repo.findByEmail(object.getEmail()).isPresent()){
            throw new IllegalArgumentException("Email already Exists");
        }
        String hashPassword = encoder.encode(object.getPassword());
        EmployeeEntity user=new EmployeeEntity(
            object.getName(),
            object.getEmail(),hashPassword );
            user.setRole("USER");
            repo.save(user);
            return "Registration Successful...";
    }
    
    public LoginResult LoginEmployee(LoginRequest request){
     EmployeeEntity user= repo.findByEmail(request.getEmail()).orElse(null);
     if(user==null){
        return new LoginResult(new LoginResponse(null,null,"Invalid Credentials",null),null);
    }
    Boolean password=encoder.matches(request.getPassword(),user.getPassword());
    if(!password){
        return new LoginResult(new LoginResponse(null,null,"Invalid Credentials",null),null);
    }
    String accesstoken=jwtService.generateToken(user.getEmail(),user.getRole());
    String refreshtoken=refreshTokenService.createRefreshToken(user);
    return new LoginResult(new  LoginResponse(user.getName(),user.getEmail(),"Login Successful..",accesstoken),refreshtoken);
}
public ProfileResponse getProfile(String email) {

    var result = repo.findByEmail(email);

    EmployeeEntity entity = result.orElseThrow(()-> new EmployeeNotFoundException("Employee Not found"));

    return new ProfileResponse(
        entity.getName(),
        entity.getEmail(),
        entity.getRole()
    );
}
public LoginResult refreshSession(String rawToken){
    var result =refreshTokenService.rotateRefreshToken(rawToken);
    String newAccessToken=jwtService.generateToken(result.email(),result.role() );
    LoginResponse response=new LoginResponse(result.name(), result.email(), "Token refreshed successfully..", newAccessToken);
    return new LoginResult(response, result.refreshToken());
}
public void logout(String refreshToken) {
    refreshTokenService.revokeRefreshToken(refreshToken);
}
@Transactional
public void createEmployee(EmployeeRequest request){
     if(repo.findByEmail(request.getEmail()).isPresent()) {throw new IllegalArgumentException("Email already exists");}
     String hashpassword=encoder.encode(request.getInitialPassword());
     EmployeeEntity entity=new EmployeeEntity(
        request.getName(),
        request.getEmail(),
        hashpassword
     );
     entity.setDepartment(request.getDepartment());
     entity.setDesignation(request.getDesignation());
     entity.setSalary(request.getSalary());
     entity.setRole("USER");
     repo.save(entity);
}

public List<EmployeeResponse> getEmployee(){
    List<EmployeeEntity> employees=repo.findAll();
     return  employees.stream()
                     .map(employee-> new EmployeeResponse(
                        employee.getId(), employee.getName(), employee.getEmail(), employee.getDepartment(), employee.getDesignation(),employee.getSalary()))
                        .toList();
                    

}
public void deleteEmployee(Long id){
 EmployeeEntity entity=repo.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee not found"));
 repo.delete(entity);
}
@Transactional
public void updateEmployee(Long id, EmployeeUpdateRequest request){
    EmployeeEntity entity=repo.findById(id).orElseThrow(()-> new EmployeeNotFoundException("Employee not found"));
    repo.findByEmail(request.getEmail())
        .filter(existing-> !existing.getId().equals(id))
        .ifPresent(existing->{
            throw new  IllegalArgumentException("Email already exists");
        });
    entity.setEmail(request.getEmail());
    entity.setDesignation(request.getDesignation());
    entity.setDepartment(request.getDepartment());
    entity.setName(request.getName());
    entity.setSalary(request.getSalary());
    repo.save(entity);

}

}
