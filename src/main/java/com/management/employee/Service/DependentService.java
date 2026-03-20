package com.management.employee.Service;

import com.management.employee.model.EmployeeDependentsDTO;

import java.util.List;

public interface DependentService {
    public void addDependent(Integer employeeId, List<EmployeeDependentsDTO> dependentDTOs);
}
