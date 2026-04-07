package com.management.employee.Converter;

import org.springframework.stereotype.Component;

import com.management.employee.Entity.PayrollEntity;
import com.management.employee.model.PayrollDTO;

@Component
public class PayrollConverter {
    public PayrollDTO convertToDTO(PayrollEntity payrollEntity) {
        // Lấy tháng và năm từ LocalDate, xử lý null an toàn
        String monthString = payrollEntity.getMonth() != null ? payrollEntity.getMonth().substring(5) : null;
        String yearString = payrollEntity.getMonth() != null ?  payrollEntity.getMonth().substring(0, 4) : null;

        // Sử dụng Builder pattern của Lombok để tạo DTO
        return PayrollDTO.builder()
                .month(monthString)
                .year(yearString)
                .salary(payrollEntity.getSalary())
                .monthlyBonus(payrollEntity.getMonthlyBonus())
                .build();
    }
}
