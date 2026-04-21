package com.management.employee.Service.Impl;

import com.management.employee.Entity.DepartmentEntity;
import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Entity.ManagerDepartmentEntity;
import com.management.employee.Repository.DepartmentRepository;
import com.management.employee.Repository.ManagerDepartmentRepository;
import com.management.employee.Service.DepartmentService;
import com.management.employee.model.DepartmentDTO;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ManagerDepartmentRepository managerDepartmentRepository;

    @Override
    public List<DepartmentDTO> getAllDepartments() {
        List<DepartmentEntity> departments = departmentRepository.findAll();
        return departments.stream().map(department -> modelMapper.map(department, DepartmentDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void addDepartment(DepartmentDTO departmentDTO) {
        DepartmentEntity department = new DepartmentEntity();
        department.setName(departmentDTO.getName());
        department.setFoundedDate(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        departmentRepository.save(department);
    }

    @Override
    public List<DepartmentDTO> getManagerLeaders(EmployeeAccountEntity employeeAccountEntity) {
        String role = employeeAccountEntity.getRole();
        Integer employeeId = employeeAccountEntity.getEmployee().getId();
        List<DepartmentEntity> departments = new ArrayList<>();
        if (role.equals("MANAGER")) {
            List<ManagerDepartmentEntity> managerDepartments = managerDepartmentRepository.findByEmployeeId(employeeId);
            departments = managerDepartments.stream().map(ManagerDepartmentEntity::getDepartment)
                    .collect(Collectors.toList());
        } else if (role.equals("LEAD")) {
            departments.add(employeeAccountEntity.getEmployee().getDepartment());
        }
        return departments.stream().map(department -> modelMapper.map(department, DepartmentDTO.class))
                .collect(Collectors.toList());
    }
}
