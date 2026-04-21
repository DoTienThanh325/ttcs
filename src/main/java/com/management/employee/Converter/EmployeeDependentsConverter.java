package com.management.employee.Converter;

import org.springframework.stereotype.Component;

import com.management.employee.Entity.EmployeeDependentsEntity;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EmployeeDependentsDTO;

@Component
public class EmployeeDependentsConverter {

    public EmployeeDependentsEntity convertToEntity(EmployeeDependentsDTO employeeDependentsDTO) {
        EmployeeDependentsEntity employeeDependentsEntity = new EmployeeDependentsEntity();
        employeeDependentsEntity.setName(employeeDependentsDTO.getName());
        employeeDependentsEntity.setRelationship(employeeDependentsDTO.getRelationship());
        employeeDependentsEntity.setBirthday(DateFormatter.parseVietnamese(employeeDependentsDTO.getBirthday()));
        employeeDependentsEntity
                .setDeductionStartDate(DateFormatter.parseVietnamese(employeeDependentsDTO.getDeductionStartDate()));
        employeeDependentsEntity
                .setDeductionEndDate(DateFormatter.parseVietnamese(employeeDependentsDTO.getDeductionEndDate()));
        return employeeDependentsEntity;
    }
}
