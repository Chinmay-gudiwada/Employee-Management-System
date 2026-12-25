package com.example.employee.Security;

import java.io.IOException;

import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JwtAuthFilter
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
      private JwtService jwtService;
      public  JwtAuthFilter(JwtService jwtService){
        this.jwtService=jwtService;
      }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader= request.getHeader("Authorization");
        if(authHeader!=null && authHeader.startsWith("Bearer ")){
            String token=authHeader.substring(7);
            if(jwtService.isValidToken(token)){
               String email=jwtService.extractEmail(token);
               String role=jwtService.extractRole(token);
               SimpleGrantedAuthority authority=new SimpleGrantedAuthority("ROLE_"+role);
               UsernamePasswordAuthenticationToken authenticationToken=new UsernamePasswordAuthenticationToken
               (email,null, Collections.singleton(authority));
               SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}