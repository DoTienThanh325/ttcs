package com.management.employee.Converter;

import java.util.*;

import com.management.employee.Entity.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EducationLevelDTO;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeDependentsDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;

@Component
public class EmployeeConverter {
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EmployeeDependentsConverter employeeDependentsConverter;

    public EmployeeDTO convertToDTO(EmployeeEntity employeeEntity) {
        EmployeeDTO employeeDTO = modelMapper.map(employeeEntity, EmployeeDTO.class);
        employeeDTO.setDepartment(employeeEntity.getDepartment().getName());
        employeeDTO.setJob(employeeEntity.getJob().getJobName());
        employeeDTO.setAvatarUrl(employeeEntity.getEmployeeAccount().getAvatarUrl());
        employeeDTO.setBasicSalary(
                employeeEntity.getContract() != null ? employeeEntity.getContract().getBasicSalary() : null);
        employeeDTO.setStartContractDate(employeeEntity.getContract() != null
                ? DateFormatter.formatToVietnamese(employeeEntity.getContract().getStartDate())
                : null);
        employeeDTO.setEndContractDate(employeeEntity.getContract() != null
                ? DateFormatter.formatToVietnamese(employeeEntity.getContract().getEndDate())
                : null);
        employeeDTO.setBirthday(
                employeeEntity.getBirthday() != null ? DateFormatter.formatToVietnamese(employeeEntity.getBirthday())
                        : null);

        List<EducationLevelEntity> educationLevels = employeeEntity.getEducationLevels();
        if (educationLevels != null) {
            List<EducationLevelDTO> educationLevelList = new ArrayList<>();
            for (EducationLevelEntity educationLevel : educationLevels) {
                EducationLevelDTO educationLevelDTO = new EducationLevelDTO(educationLevel.getInstitution(),
                        educationLevel.getMajor(), educationLevel.getQualification());
                educationLevelList.add(educationLevelDTO);
            }
            employeeDTO.setEducationLevelList(educationLevelList);
        }

        List<EmployeeDependentsEntity> dependents = employeeEntity.getEmployeeDependents();
        if (dependents != null) {
            List<EmployeeDependentsDTO> dependentsList = new ArrayList<>();
            for (EmployeeDependentsEntity dependent : dependents) {
                EmployeeDependentsDTO dependentDTO = new EmployeeDependentsDTO(dependent.getName(),
                        dependent.getRelationship(), dependent.getBirthday() != null
                                ? DateFormatter.formatToVietnamese(dependent.getBirthday())
                                : null,
                        dependent.getDeductionStartDate() != null
                                ? DateFormatter.formatToVietnamese(dependent.getDeductionStartDate())
                                : null,
                        dependent.getDeductionEndDate() != null
                                ? DateFormatter.formatToVietnamese(dependent.getDeductionEndDate())
                                : null);
                dependentsList.add(dependentDTO);
            }
            employeeDTO.setDependentsList(dependentsList);
        }

        List<InsuranceEntity> insurances = employeeEntity.getInsurances();
        if (insurances != null) {
            List<String> insuranceNames = new ArrayList<>();
            for (InsuranceEntity insurance : insurances) {
                insuranceNames.add(insurance.getInsuranceName());
            }
            employeeDTO.setInsurances(insuranceNames);
        }
        return employeeDTO;
    }

    public void convertToEntity(EmployeeDTO employeeDTO, EmployeeEntity employeeEntity) {
        // Manually set fields to avoid ModelMapper ambiguity with contract dates
        if (employeeDTO.getName() != null && !employeeDTO.getName().trim().isEmpty()) {
            employeeEntity.setName(employeeDTO.getName());
        }
        if (employeeDTO.getEmail() != null && !employeeDTO.getEmail().trim().isEmpty()) {
            employeeEntity.setEmail(employeeDTO.getEmail());
        }
        if (employeeDTO.getPhoneNumber() != null && !employeeDTO.getPhoneNumber().trim().isEmpty()) {
            employeeEntity.setPhoneNumber(employeeDTO.getPhoneNumber());
        }
        if (employeeDTO.getAddress() != null && !employeeDTO.getAddress().trim().isEmpty()) {
            employeeEntity.setAddress(employeeDTO.getAddress());
        }
        if (employeeDTO.getGender() != null && !employeeDTO.getGender().trim().isEmpty()) {
            employeeEntity.setGender(employeeDTO.getGender());
        }
        if (employeeDTO.getBirthday() != null && !employeeDTO.getBirthday().trim().isEmpty()) {
            employeeEntity.setBirthday(DateFormatter.parseVietnamese(employeeDTO.getBirthday()));
        }

        // Handle contract dates separately
        if (employeeDTO.getStartContractDate() != null || employeeDTO.getEndContractDate() != null) {
            ContractEntity contract = employeeEntity.getContract();
            if (contract == null) {
                contract = new ContractEntity();
                employeeEntity.setContract(contract);
            }
            if (employeeDTO.getStartContractDate() != null && !employeeDTO.getStartContractDate().trim().isEmpty()) {
                contract.setStartDate(DateFormatter.parseVietnamese(employeeDTO.getStartContractDate()));
            }
            if (employeeDTO.getEndContractDate() != null && !employeeDTO.getEndContractDate().trim().isEmpty()) {
                contract.setEndDate(DateFormatter.parseVietnamese(employeeDTO.getEndContractDate()));
            }
        }

        // Handle basic salary
        if (employeeDTO.getBasicSalary() != null) {
            ContractEntity contract = employeeEntity.getContract();
            if (contract == null) {
                contract = new ContractEntity();
                employeeEntity.setContract(contract);
            }
            contract.setBasicSalary(employeeDTO.getBasicSalary());
        }

        // Handle dependents
        if (employeeDTO.getDependentsList() != null) {
            List<EmployeeDependentsEntity> dependentsList = new ArrayList<>();
            for (EmployeeDependentsDTO dependentDTO : employeeDTO.getDependentsList()) {
                dependentsList.add(employeeDependentsConverter.convertToEntity(dependentDTO));
            }
            employeeEntity.setEmployeeDependents(dependentsList);
        }
    }

    public EmployeeHomeAdminDTO convertToHomeAdminDTO(EmployeeEntity employeeEntity) {
        EmployeeHomeAdminDTO employeeHomeAdminDTO = modelMapper.map(employeeEntity, EmployeeHomeAdminDTO.class);
        employeeHomeAdminDTO.setDepartment(employeeEntity.getDepartment().getName());
        employeeHomeAdminDTO.setJob(employeeEntity.getJob().getJobName());
        employeeHomeAdminDTO.setStatus(
                employeeEntity.getEmployeeAccount().getStatus().equalsIgnoreCase("ONLINE") ? "Online" : "Offline");
        employeeHomeAdminDTO.setAvatarUrl(employeeEntity.getEmployeeAccount().getAvatarUrl());
        return employeeHomeAdminDTO;
    }

}
