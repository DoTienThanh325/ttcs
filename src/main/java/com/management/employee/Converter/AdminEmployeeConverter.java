package com.management.employee.Converter;

import java.util.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.management.employee.Entity.EducationLevelEntity;
import com.management.employee.Entity.EmployeeDependentsEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.model.EducationLevelDTO;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeDependentsDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;

@Component
public class AdminEmployeeConverter {
    @Autowired
    private ModelMapper modelMapper;

    public EmployeeDTO convertToDTO(EmployeeEntity employeeEntity) {
        EmployeeDTO employeeDTO = modelMapper.map(employeeEntity, EmployeeDTO.class);
        employeeDTO.setDepartment(employeeEntity.getDepartment().getName());
        employeeDTO.setJob(employeeEntity.getJob().getJobName());
        employeeDTO.setAvatarUrl(employeeEntity.getEmployeeAccount().getAvatarUrl());
        employeeDTO.setBasicSalary(employeeEntity.getContract() != null ? employeeEntity.getContract().getBasicSalary() : null);
        employeeDTO.setStartContractDate(employeeEntity.getContract() != null ? employeeEntity.getContract().getStartDate().toString() : null);
        employeeDTO.setEndContractDate(employeeEntity.getContract() != null ? employeeEntity.getContract().getEndDate().toString() : null);

        List<EducationLevelEntity> educationLevels = employeeEntity.getEducationLevels();
        List<EducationLevelDTO> educationLevelList = new ArrayList<>();
        for(EducationLevelEntity educationLevel : educationLevels) {
            EducationLevelDTO educationLevelDTO = new EducationLevelDTO(educationLevel.getInstitution(), educationLevel.getMajor(), educationLevel.getQualification());
            educationLevelList.add(educationLevelDTO);
        }
        employeeDTO.setEducationLevelList(educationLevelList);

        List<EmployeeDependentsEntity> dependents = employeeEntity.getEmployeeDependents();
        List<EmployeeDependentsDTO> dependentsList = new ArrayList<>();
        for(EmployeeDependentsEntity dependent : dependents) {
            EmployeeDependentsDTO dependentDTO = new EmployeeDependentsDTO(dependent.getName(), dependent.getRelationship());
            dependentsList.add(dependentDTO);
        }
        employeeDTO.setDependentsList(dependentsList);
        return employeeDTO;
    }

    public EmployeeHomeAdminDTO convertToHomeAdminDTO(EmployeeEntity employeeEntity) {
        EmployeeHomeAdminDTO employeeHomeAdminDTO = modelMapper.map(employeeEntity, EmployeeHomeAdminDTO.class);
        employeeHomeAdminDTO.setDepartment(employeeEntity.getDepartment().getName());
        employeeHomeAdminDTO.setJob(employeeEntity.getJob().getJobName());
        employeeHomeAdminDTO.setStatus(employeeEntity.getEmployeeAccount().getStatus().equalsIgnoreCase("Active") ? "Online" : "Offline");
        return employeeHomeAdminDTO;
    }

}
