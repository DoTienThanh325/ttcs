package com.management.employee.Converter;

import org.springframework.stereotype.Component;

import com.management.employee.Entity.DepartmentEntity;
import com.management.employee.Entity.ManagerDepartmentEntity;
import com.management.employee.model.ManagerDepartmentDTO;

@Component
public class ManagerDepartmentConverter {
    public ManagerDepartmentDTO convertToDTO(ManagerDepartmentEntity managerDepartmentEntity) {
        DepartmentEntity departmentEntity = managerDepartmentEntity.getDepartment();
        ManagerDepartmentDTO managerDepartmentDTO = ManagerDepartmentDTO.builder()
                .departmentId(departmentEntity.getId())
                .departmentName(departmentEntity.getName())
                .build();
        return managerDepartmentDTO;
    }
}
