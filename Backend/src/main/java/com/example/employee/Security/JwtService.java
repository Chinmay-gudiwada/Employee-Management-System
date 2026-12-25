package com.example.employee.Security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    private SecretKey getSigningkey(){
        byte[] keyBytes=Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public  String generateToken(String email,String role){ 
      return   Jwts.builder()
            .subject(email)
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis()+1000L*60*15))
            .signWith(getSigningkey())
            .compact();
      
    }
    public String extractEmail(String token){
       return Jwts.parser()
            .verifyWith(getSigningkey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }
     public String extractRole(String token){
       return Jwts.parser()
            .verifyWith(getSigningkey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("role",String.class);
    }
   public boolean isValidToken(String token){
    try{
        Jwts.parser()
         .verifyWith(getSigningkey())
         .build()
         .parseSignedClaims(token);
        return true;
    }
    catch(Exception e){
        return false;
    }

   }
}
