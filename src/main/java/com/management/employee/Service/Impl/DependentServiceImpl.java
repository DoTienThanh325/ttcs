package com.management.employee.Service.Impl;

import com.management.employee.Converter.EmployeeDependentsConverter;
import com.management.employee.Entity.EmployeeDependentsEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Service.DependentService;
import com.management.employee.model.EmployeeDependentsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DependentServiceImpl implements DependentService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeDependentsConverter employeeDependentsConverter;

    @Override
    public void addDependent(Integer employeeId, EmployeeDependentsDTO dependentDTO) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));
        List<EmployeeDependentsEntity> dependents = employee.getEmployeeDependents();

        if (dependentDTO == null) {
            throw new RuntimeException("Dependent list must not be empty");
        }

        EmployeeDependentsEntity dependent = employeeDependentsConverter.convertToEntity(dependentDTO);
        dependent.setEmployee(employee);
        dependents.add(dependent);
        employee.setEmployeeDependents(dependents);
        employeeRepository.save(employee);
    }
}
