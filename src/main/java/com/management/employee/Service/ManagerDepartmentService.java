package com.management.employee.Service;

import java.util.List;

import com.management.employee.model.ManagerDepartmentDTO;

public interface ManagerDepartmentService {
    List<ManagerDepartmentDTO> findDepartmentList(Integer employeeId);
}
