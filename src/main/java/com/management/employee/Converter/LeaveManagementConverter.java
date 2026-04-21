package com.management.employee.Converter;

import org.springframework.stereotype.Component;

import com.management.employee.Entity.LeaveManagementEntity;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.LeaveManagementDTO;

@Component
public class LeaveManagementConverter {
    public LeaveManagementDTO toDTO(LeaveManagementEntity leaveManagementEntity) {
        return LeaveManagementDTO.builder()
                .id(leaveManagementEntity.getId())
                .employeeId(leaveManagementEntity.getEmployee().getId())
                .employeeName(leaveManagementEntity.getEmployee().getName())
                .leaveType(leaveManagementEntity.getLeaveType())
                .startDate(DateFormatter.formatToVietnamese(leaveManagementEntity.getStartDate()))
                .endDate(DateFormatter.formatToVietnamese(leaveManagementEntity.getEndDate()))
                .reason(leaveManagementEntity.getReason())
                .approvalStatus(leaveManagementEntity.getApprovalStatus())
                .build();
    }

    public LeaveManagementEntity toEntity(LeaveManagementDTO leaveManagementDTO) {
        return LeaveManagementEntity.builder()
                .leaveType(leaveManagementDTO.getLeaveType())
                .startDate(DateFormatter.parseVietnamese(leaveManagementDTO.getStartDate()))
                .endDate(DateFormatter.parseVietnamese(leaveManagementDTO.getEndDate()))
                .reason(leaveManagementDTO.getReason())
                .approvalStatus(leaveManagementDTO.getApprovalStatus())
                .build();
    }
}
