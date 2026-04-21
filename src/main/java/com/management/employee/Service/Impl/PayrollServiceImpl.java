package com.management.employee.Service.Impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.PayrollConverter;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.PayrollEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Repository.PayrollRepository;
import com.management.employee.Service.PayrollService;
import com.management.employee.model.PayrollDTO;

@Service
public class PayrollServiceImpl implements PayrollService {
    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private PayrollConverter payrollConverter;

    @Autowired
    private EmployeeRepository employeeRepository;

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

    @Override
    public void createPayroll(Integer employeeId, Double monthlyBonus) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với ID: " + employeeId));

        if (employeeEntity.getContract() == null || employeeEntity.getJob() == null) {
            throw new IllegalStateException(
                    "Nhân viên " + employeeId + " thiếu thông tin Hợp đồng hoặc Vị trí công việc.");
        }

        Double basicSalary = employeeEntity.getContract().getBasicSalary();
        Double salaryCoefficient = employeeEntity.getJob().getSalaryCoefficient();

        if (basicSalary == null || salaryCoefficient == null) {
            throw new IllegalStateException("Chưa thiết lập Lương cơ bản hoặc Hệ số lương cho nhân viên " + employeeId);
        }
        String formattedMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        PayrollEntity payrollEntity = PayrollEntity.builder()
                .month(formattedMonth)
                .monthlyBonus(monthlyBonus)
                .salary(basicSalary * salaryCoefficient)
                .employee(employeeEntity)
                .build();

        payrollRepository.save(payrollEntity);
    }

}
