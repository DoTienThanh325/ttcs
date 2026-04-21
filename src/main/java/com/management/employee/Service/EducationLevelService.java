package com.management.employee.Service;

import java.util.List;

import com.management.employee.model.EducationLevelDTO;

public interface EducationLevelService {
    void addEducationLevel(EducationLevelDTO educationLevelDTO, Integer employeeId);
    List<EducationLevelDTO> findByEmployeeId(Integer employeeId);
}
