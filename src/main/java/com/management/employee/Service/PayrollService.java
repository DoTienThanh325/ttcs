package com.management.employee.Service;

import java.util.List;

import com.management.employee.model.PayrollDTO;

public interface PayrollService {
    List<PayrollDTO> findByEmployeeId(Integer employeeId);

    void createPayroll(Integer employeeId, Double monthlyBonus);
}
