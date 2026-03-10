package com.management.employee.Service;

import com.management.employee.Entity.EmployeeAccountEntity;

public interface EmployeeAccountService {
    // EmployeeAccountEntity createEmployeeAccount(EmployeeAccountDTO employeeAccountDTO);
    String login(String username, String password) throws Exception;
}
