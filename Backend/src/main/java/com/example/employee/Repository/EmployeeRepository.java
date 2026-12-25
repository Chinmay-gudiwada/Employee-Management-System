package com.example.employee.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.employee.Entity.EmployeeEntity;

/**
 * EmployeeRepository
 */
@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeEntity,Long>{
    Optional<EmployeeEntity> findByEmail(String email);


    
}