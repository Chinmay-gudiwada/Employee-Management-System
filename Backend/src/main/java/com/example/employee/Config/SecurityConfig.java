package com.example.employee.Config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.employee.Security.JwtAuthFilter;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.config.http.SessionCreationPolicy;


@Configuration
public class SecurityConfig {
  private JwtAuthFilter jwtAuthFilter;
  public SecurityConfig(JwtAuthFilter jwtAuthFilter){
    this.jwtAuthFilter=jwtAuthFilter;
  }
    @Bean
  public PasswordEncoder passwordEncoder(){
    return new  BCryptPasswordEncoder();
  }
  @Bean
  public CorsConfigurationSource corsConfigurationSource(){
    CorsConfiguration configuration=new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
    configuration.setAllowedMethods(Arrays.asList("GET","PUT","POST","DELETE","PATCH","OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
  @Bean
 public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
  httpSecurity
  .cors(cors->{})
             .csrf(csrf->csrf.disable())
             .sessionManagement(session->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
              )
             .authorizeHttpRequests(auth-> auth
              .requestMatchers("/employee/register","/employee/login",
                "/employee/refresh","/employee/logout"
              ).permitAll()
              .requestMatchers("/employee/profile").authenticated()
              .requestMatchers("/employee/admin/**").hasRole("ADMIN")
              .requestMatchers(HttpMethod.POST,"/employee").hasRole("ADMIN")
              .requestMatchers(HttpMethod.DELETE,"/employee/**").hasRole("ADMIN")
              .anyRequest().permitAll())
              .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request,response,authException)->{
                  response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                })
                .accessDeniedHandler((request,response,authException)->{
                  response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                })
                
              )
               .addFilterBefore(
                    jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class
               );

             
  return httpSecurity.build();
  
 }


    
}
