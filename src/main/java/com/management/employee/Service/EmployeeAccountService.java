package com.management.employee.Service;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.EmployeeSignUpDTO;

public interface EmployeeAccountService {
    // EmployeeAccountEntity createEmployeeAccount(EmployeeAccountDTO employeeAccountDTO);
    String login(String username, String password) throws Exception;
    EmployeeAccountEntity createEmployeeAccount(EmployeeSignUpDTO employeeSignUpDTO);
}
