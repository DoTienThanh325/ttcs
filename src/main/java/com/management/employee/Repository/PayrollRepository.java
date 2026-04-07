package com.management.employee.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.PayrollEntity;

public interface PayrollRepository extends JpaRepository<PayrollEntity, Integer> {
    List<PayrollEntity> findByEmployeeId(Integer employeeId);
}
