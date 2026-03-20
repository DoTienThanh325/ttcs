package com.management.employee.Repository;

import com.management.employee.Entity.EmployeeInsuranceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeInsuranceRepository extends JpaRepository<EmployeeInsuranceEntity, Integer> {
}
