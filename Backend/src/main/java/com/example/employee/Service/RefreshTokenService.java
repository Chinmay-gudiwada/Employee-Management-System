package com.example.employee.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.employee.Entity.EmployeeEntity;
import com.example.employee.Entity.RefreshToken;
import com.example.employee.Repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository){
        this.refreshTokenRepository=refreshTokenRepository;
    }
    public record RotationResult( 
         String refreshToken,
        String name,
        String email,
        String role )  { }
    private String generateToken(){
    byte[] randombytes=new byte[64];
    new SecureRandom().nextBytes(randombytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(randombytes);
    }
    private String hashToken(String token){
        try{
            MessageDigest digest= MessageDigest.getInstance("SHA-256");
            byte [] hash= digest.digest(
                token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        }
        catch(Exception e){
            throw new IllegalStateException("Unable to hash refresh token ", e);
        }
    }
    public  String createRefreshToken(EmployeeEntity employee){
        String rawtoken=generateToken();
        RefreshToken refreshToken =new RefreshToken();
        refreshToken.setToken(hashToken(rawtoken));
        refreshToken.setEmployee(employee);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshToken);
        return  rawtoken;
    }
    public RefreshToken verifyRefreshToken(String rawToken){
             if (rawToken == null || rawToken.isBlank()) {
    throw new RuntimeException("Refresh token is required");
}
        String hashedToken=hashToken(rawToken);
        RefreshToken refreshToken=refreshTokenRepository.findByToken(hashedToken)
                             .orElseThrow(()->new RuntimeException("Invalid Refresh Token"));
        if(refreshToken.isRevoked()){
            throw new RuntimeException("Refresh Token is Revoked");
        }
        if(refreshToken.getExpiryDate().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Refresh Token has expired");
        }
     return refreshToken;
    }
    
    @Transactional
    public RotationResult rotateRefreshToken(String rawToken){
        RefreshToken oldToken= verifyRefreshToken(rawToken);
        EmployeeEntity employee= oldToken.getEmployee();
        String name=employee.getName();
        String email=employee.getEmail();
        String role=employee.getRole();
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);
        String newRawToken=generateToken();
        RefreshToken newToken =new RefreshToken();
        newToken.setToken(hashToken(newRawToken));
        newToken.setEmployee(employee);
        newToken.setExpiryDate(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(newToken);
        return new RotationResult(
            newRawToken,
            name,
            email,
            role  );

    }
    @Transactional
public void revokeRefreshToken(String rawToken) {

    if (rawToken == null || rawToken.isBlank()) {
        return;
    }

    String hashedToken = hashToken(rawToken);

    RefreshToken refreshToken = refreshTokenRepository
            .findByToken(hashedToken)
            .orElse(null);

    if (refreshToken != null) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}
}
