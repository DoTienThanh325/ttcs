package com.management.employee.Service;

import java.util.*;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;

public interface EmployeeService {
    EmployeeDTO findById(Integer id);
    List<EmployeeHomeAdminDTO> findAll();
    List<EmployeeHomeAdminDTO> findByNameAndDepartment(String name, String department);
    List<EmployeeHomeAdminDTO> findByStatus();
    List<EmployeeHomeAdminDTO> findByDepartment_Id(Integer departmentId);
    List<EmployeeHomeAdminDTO> findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(String jobName, String excludedJobName);
    void createEmployee(EmployeeSignUpDTO employeeSignUpDTO) throws Exception;
} 