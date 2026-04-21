package com.management.employee.Service;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.DepartmentDTO;

import java.util.List;

public interface DepartmentService {
    List<DepartmentDTO> getAllDepartments();

    void addDepartment(DepartmentDTO departmentDTO);

    List<DepartmentDTO> getManagerLeaders(EmployeeAccountEntity employeeAccountEntity);
}
