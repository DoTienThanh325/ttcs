package com.management.employee.Service;

import java.util.*;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;
import com.management.employee.model.EmployeeTaskAssigedDTO;

public interface EmployeeService {
    EmployeeDTO findById(Integer id);

    List<EmployeeHomeAdminDTO> findAll();

    List<EmployeeHomeAdminDTO> findByNameAndDepartment(String name, String department);

    List<EmployeeHomeAdminDTO> findByStatus(Integer employeeId);

    List<EmployeeHomeAdminDTO> findByDepartment_Id(Integer departmentId);

    List<EmployeeHomeAdminDTO> findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(String jobName,
            String excludedJobName);

    void createEmployee(EmployeeSignUpDTO employeeSignUpDTO) throws Exception;

    void updateInfo(Integer employeeId, EmployeeDTO employeeDTO);

    void addInsurance(Integer employeeId, Map<String, List<Integer>> request);

    EmployeeDTO viewProfile(Integer employeeId);

    List<EmployeeHomeAdminDTO> findByDepartment(EmployeeAccountEntity employeeAccountEntity);

    void changeEmployeeInfo(Map<String, String> employeeInfo, Integer employeeId);

    void deleteEmployee(Integer employeeId);

    List<EmployeeHomeAdminDTO> getAssignableEmployees(Integer employeeId);

    // get list employee assigned to task
    List<EmployeeTaskAssigedDTO> getAssignedTasks(Integer taskId);
}