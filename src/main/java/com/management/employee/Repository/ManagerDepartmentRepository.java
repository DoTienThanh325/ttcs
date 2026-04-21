package com.management.employee.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.ManagerDepartmentEntity;

public interface ManagerDepartmentRepository extends JpaRepository<ManagerDepartmentEntity, Integer> {
    List<ManagerDepartmentEntity> findByEmployeeId(Integer managerId);
}
