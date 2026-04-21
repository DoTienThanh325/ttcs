package com.management.employee.Service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Entity.EducationLevelEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Repository.EducationLevelRepository;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Service.EducationLevelService;
import com.management.employee.model.EducationLevelDTO;
import java.util.*;

@Service
public class EducationLevelServiceImpl implements EducationLevelService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EducationLevelRepository educationLevelRepository;

    @Override
    public void addEducationLevel(EducationLevelDTO educationLevelDTO, Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + employeeId));
        EducationLevelEntity educationLevelEntity = new EducationLevelEntity();
        educationLevelEntity.setInstitution(educationLevelDTO.getInstitution());
        educationLevelEntity.setMajor(educationLevelDTO.getMajor());
        educationLevelEntity.setQualification(educationLevelDTO.getQualification());
        educationLevelEntity.setEmployee(employeeEntity);

        educationLevelRepository.save(educationLevelEntity);
    }

    @Override
    public List<EducationLevelDTO> findByEmployeeId(Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + employeeId));
        List<EducationLevelDTO> educationLevelDTOs = new ArrayList<>();
        for (EducationLevelEntity educationLevelEntity : employeeEntity.getEducationLevels()) {
            EducationLevelDTO educationLevelDTO = new EducationLevelDTO();
            educationLevelDTO.setInstitution(educationLevelEntity.getInstitution());
            educationLevelDTO.setMajor(educationLevelEntity.getMajor());
            educationLevelDTO.setQualification(educationLevelEntity.getQualification());
            educationLevelDTOs.add(educationLevelDTO);
        }
        return educationLevelDTOs;
    }
}
