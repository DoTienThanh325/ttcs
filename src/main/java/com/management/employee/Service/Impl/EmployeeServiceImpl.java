package com.management.employee.Service.Impl;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.EmployeeConverter;
import com.management.employee.Entity.*;
import com.management.employee.Repository.*;
import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.Service.EmployeeService;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeConverter employeeConverter;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private EmployeeAccountService employeeAccountService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private JobRepository jobRepository;

    private List<EmployeeHomeAdminDTO> convertToHomeAdminDTOList(List<EmployeeEntity> employeeEntities) {
        List<EmployeeHomeAdminDTO> employeeHomeAdminDTOs = new ArrayList<>();
        for (EmployeeEntity employeeEntity : employeeEntities) {
            EmployeeHomeAdminDTO employeeHomeAdminDTO = employeeConverter.convertToHomeAdminDTO(employeeEntity);
            employeeHomeAdminDTOs.add(employeeHomeAdminDTO);
        }
        return employeeHomeAdminDTOs;
    }

    @Override
    public List<EmployeeHomeAdminDTO> findAll() {
        List<EmployeeEntity> employeeEntities = employeeRepository.findAll();
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByNameAndDepartment(String name, String department) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByNameAndDepartment(name, department);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByStatus() {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByEmployeeAccount_Status("ACTIVE");
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByDepartment_Id(Integer departmentId) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByDepartment_Id(departmentId);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(String jobName, String excludedJobName) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(jobName, excludedJobName);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public EmployeeDTO findById(Integer id) {
        EmployeeEntity employeeEntity = employeeRepository.findById(id).orElse(null);
        if (employeeEntity != null) {
            return employeeConverter.convertToDTO(employeeEntity);
        }
        return null;
    }

    @Override
    public void createEmployee(EmployeeSignUpDTO employeeSignUpDTO) throws Exception {
        DepartmentEntity departmentEntity = departmentRepository.findByName(employeeSignUpDTO.getDepartment());
        if (departmentEntity == null) {
            throw new Exception("Department not found: " + employeeSignUpDTO.getDepartment());
        }

        JobEntity jobEntity = jobRepository.findByJobName(employeeSignUpDTO.getJob());
        if (jobEntity == null) {
            throw new Exception("Job not found: " + employeeSignUpDTO.getJob());
        }

        ContractEntity contractEntity = contractRepository.createEmployeeContract(employeeSignUpDTO);
        EmployeeAccountEntity employeeAccountEntity = employeeAccountService.createEmployeeAccount(employeeSignUpDTO);

        EmployeeEntity employeeEntity = EmployeeEntity.builder()
                        .name(employeeSignUpDTO.getName())
                        .birthday(DateFormatter.parseVietnamese(employeeSignUpDTO.getBirthday()))
                        .gender(employeeSignUpDTO.getGender())
                        .email(employeeSignUpDTO.getEmail())
                        .phoneNumber(employeeSignUpDTO.getPhoneNumber())
                        .address(employeeSignUpDTO.getAddress())
                        .department(departmentEntity)
                        .job(jobEntity)
                        .contract(contractEntity)
                        .employeeAccount(employeeAccountEntity)
                        .build();

        contractEntity.setEmployee(employeeEntity);
        employeeAccountEntity.setEmployee(employeeEntity);

        employeeRepository.save(employeeEntity);
    }

}
