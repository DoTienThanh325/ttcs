package com.management.employee.Repository.Custom.Impl;

import org.springframework.stereotype.Repository;

import com.management.employee.Entity.ContractEntity;
import com.management.employee.Repository.Custom.ContractRepositoryCustom;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EmployeeSignUpDTO;

@Repository
public class ContractRepositoryImpl implements ContractRepositoryCustom {

    @Override
    public ContractEntity createEmployeeContract(EmployeeSignUpDTO employeeSignUpDTO) {
        ContractEntity contractEntity = ContractEntity.builder()
                .startDate(DateFormatter.parseVietnamese(employeeSignUpDTO.getStartContractDate()))
                .endDate(DateFormatter.parseVietnamese(employeeSignUpDTO.getEndContractDate()))
                .basicSalary(employeeSignUpDTO.getBasicSalary())
                .build();

        return contractEntity;
    }

}
