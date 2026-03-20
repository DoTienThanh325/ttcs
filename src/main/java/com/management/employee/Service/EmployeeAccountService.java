package com.management.employee.Service;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeSignUpDTO;

import java.util.Map;

public interface EmployeeAccountService {
    // EmployeeAccountEntity createEmployeeAccount(EmployeeAccountDTO employeeAccountDTO);
    String login(String username, String password) throws Exception;
    EmployeeAccountEntity createEmployeeAccount(EmployeeSignUpDTO employeeSignUpDTO);
    void changeAvatar(Integer employeeId, String avatarUrl);
    EmployeeDTO viewProfile(Integer employeeId);
    void updateInfo(Integer employeeId, EmployeeDTO employeeDTO);
    void changePassword(Integer employeeId, Map<String, String> request);
}
