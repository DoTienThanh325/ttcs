package com.management.employee.Repository.Custom;

import com.management.employee.Entity.ContractEntity;
import com.management.employee.model.EmployeeSignUpDTO;

public interface ContractRepositoryCustom {
    ContractEntity createEmployeeContract(EmployeeSignUpDTO employeeSignUpDTO);
}
