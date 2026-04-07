package com.management.employee.Service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.PayrollConverter;
import com.management.employee.Entity.PayrollEntity;
import com.management.employee.Repository.PayrollRepository;
import com.management.employee.Service.PayrollService;
import com.management.employee.model.PayrollDTO;

@Service
public class PayrollServiceImpl implements PayrollService {
    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private PayrollConverter payrollConverter;

    @Override
    public List<PayrollDTO> findByEmployeeId(Integer employeeId) {
        List<PayrollEntity> payrollEntities = payrollRepository.findByEmployeeId(employeeId);
        System.out.println(payrollEntities);
        List<PayrollDTO> payrolls = payrollEntities.stream().map(payrollEntity -> {
            return payrollConverter.convertToDTO(payrollEntity);
        })
                .collect(Collectors.toList());
        return payrolls;
    }

}
