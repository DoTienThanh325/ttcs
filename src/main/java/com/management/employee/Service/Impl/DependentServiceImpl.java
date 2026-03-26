package com.management.employee.Service.Impl;

import com.management.employee.Entity.EmployeeDependentsEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Service.DependentService;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EmployeeDependentsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DependentServiceImpl implements DependentService {
    @Autowired
    EmployeeRepository employeeRepository;

    @Override
    public void addDependent(Integer employeeId, List<EmployeeDependentsDTO> dependentDTOs) {
        EmployeeEntity employee = employeeRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + employeeId));
        List<EmployeeDependentsEntity> dependents = employee.getEmployeeDependents();

        if(dependentDTOs == null || dependentDTOs.isEmpty()) {
            throw new RuntimeException("Danh sách người phụ thuộc không được để trống");
        }

        for (EmployeeDependentsDTO dependentDTO : dependentDTOs) {
            EmployeeDependentsEntity dependent = EmployeeDependentsEntity.builder()
                    .name(dependentDTO.getName())
                    .relationship(dependentDTO.getRelationship())
                    .birthday(DateFormatter.parseVietnamese(dependentDTO.getBirthday()))
                    .employee(employee)
                    .build();

            dependents.add(dependent);
        }

        employeeRepository.save(employee);
    }
}
