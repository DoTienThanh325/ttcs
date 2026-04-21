package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Repository.Custom.EmployeeRepositoryCustom;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Integer>, EmployeeRepositoryCustom {
    List<EmployeeEntity> findByGender(String gender);

    List<EmployeeEntity> findByIdNotAndEmployeeAccount_Status(Integer employeeId, String status);

    List<EmployeeEntity> findByEmployeeAccount_Role(String role);

    List<EmployeeEntity> findByDepartment_Id(Integer departmentId);

    List<EmployeeEntity> findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(String jobName,
            String excludedJobName);

    List<EmployeeEntity> findByDepartment_IdAndIdNot(Integer departmentId, Integer leadId);

    List<EmployeeEntity> findByDepartment_IdAndEmployeeAccount_Role(Integer departmentId, String role);
}
