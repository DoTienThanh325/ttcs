package com.management.employee.Service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.ManagerDepartmentConverter;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.ManagerDepartmentEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Service.ManagerDepartmentService;
import com.management.employee.model.ManagerDepartmentDTO;

import jakarta.transaction.Transactional;

@Service
public class ManagerDepartmentServiceImpl implements ManagerDepartmentService {
    @Autowired
    private ManagerDepartmentConverter managerDepartmentConverter;

    @Autowired
    private EmployeeRepository employeeRepository;
    @Override
    @Transactional
    public List<ManagerDepartmentDTO> findDepartmentList(Integer employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Can't find employee!"));

        List<ManagerDepartmentEntity> managerDepartmentEntities = employee.getManagerDepartmentEntities();

        return managerDepartmentEntities.stream()
                .map(mangerDepartmentEntity -> managerDepartmentConverter.convertToDTO(mangerDepartmentEntity))
                .collect(Collectors.toList());
    }

}
