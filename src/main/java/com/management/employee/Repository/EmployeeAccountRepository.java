package com.management.employee.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.EmployeeAccountEntity;

public interface EmployeeAccountRepository extends JpaRepository<EmployeeAccountEntity, Integer> {
    Optional<EmployeeAccountEntity> findByUsername(String username);
    boolean existsByUsername(String username);
}
