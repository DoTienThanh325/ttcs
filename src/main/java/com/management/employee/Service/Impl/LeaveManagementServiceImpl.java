package com.management.employee.Service.Impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.LeaveManagementConverter;
import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.LeaveManagementEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Repository.LeaveManagementRepository;
import com.management.employee.Service.LeaveManagementService;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.LeaveManagementDTO;

@Service
public class LeaveManagementServiceImpl implements LeaveManagementService {

    @Autowired
    private LeaveManagementRepository leaveManagementRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveManagementConverter leaveManagementConverter;

    @Override
    public void createLeave(LeaveManagementDTO leaveManagementDTO, Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        LeaveManagementEntity leaveManagementEntity = LeaveManagementEntity.builder()
                .leaveType(leaveManagementDTO.getLeaveType())
                .startDate(DateFormatter.parseVietnamese(leaveManagementDTO.getStartDate()))
                .endDate(DateFormatter.parseVietnamese(leaveManagementDTO.getEndDate()))
                .reason(leaveManagementDTO.getReason())
                .approvalStatus(leaveManagementDTO.getApprovalStatus())
                .employee(employeeEntity)
                .build();
        leaveManagementRepository.save(leaveManagementEntity);
    }

    @Override
    public void updateLeave(Integer leaveId) {
        LeaveManagementEntity leaveManagementEntity = leaveManagementRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));
        leaveManagementEntity.setApprovalStatus("APPROVED");
        leaveManagementRepository.save(leaveManagementEntity);
    }

    @Override
    public List<LeaveManagementDTO> getLeaves(EmployeeAccountEntity account) {
        String role = account.getRole().toUpperCase();
        Integer employeeId = account.getEmployee().getId();
        List<LeaveManagementEntity> leaves = new ArrayList<>();
        switch (role) {
            case "LEAD": {
                // Trưởng phòng: lấy đơn của nhân viên cùng phòng (trừ chính lead)
                Integer departmentId = account.getEmployee().getDepartment().getId();
                leaves = leaveManagementRepository.findByDepartmentExcludingLead(departmentId, employeeId);
                break;
            }
            case "MANAGER": {
                // Manager: lấy đơn của các lead thuộc phòng mình quản lý
                leaves = leaveManagementRepository.findLeavesByManagerId(employeeId);
                break;
            }
            case "ADMIN": {
                // Admin: chỉ lấy đơn của các manager
                leaves = leaveManagementRepository.findLeavesByManagers();
                break;
            }
            default:
                throw new RuntimeException("Role not authorized to view leave requests");
        }
        return leaves.stream().map(leaveManagementConverter::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<LeaveManagementDTO> getLeavesByEmployeeId(Integer employeeId) {
        List<LeaveManagementEntity> leaves = leaveManagementRepository.findByEmployeeId(employeeId);
        return leaves.stream().map(leaveManagementConverter::toDTO).collect(Collectors.toList());
    }

}