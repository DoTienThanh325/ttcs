package com.management.employee.Service.Impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.LeaveManagementConverter;
import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.LeaveManagementEntity;
import com.management.employee.Entity.ManagerDepartmentEntity;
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

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Override
    public void createLeave(LeaveManagementDTO leaveManagementDTO, Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        LeaveManagementEntity leaveManagementEntity = LeaveManagementEntity.builder()
                .leaveType(leaveManagementDTO.getLeaveType())
                .startDate(DateFormatter.parseVietnamese(leaveManagementDTO.getStartDate()))
                .endDate(DateFormatter.parseVietnamese(leaveManagementDTO.getEndDate()))
                .reason(leaveManagementDTO.getReason())
                .approvalStatus("PENDING")
                .employee(employeeEntity)
                .build();
        leaveManagementRepository.save(leaveManagementEntity);

        // Xác định người cần gửi thông báo WebSocket (supervisor) dựa theo Role
        String role = employeeEntity.getEmployeeAccount().getRole().toUpperCase();
        Integer departmentId = employeeEntity.getDepartment().getId();
        List<Integer> recipientIds = new ArrayList<>();

        switch (role) {
            case "STAFF": {
                // Nhân viên -> Gửi cho Trưởng phòng (LEAD) của phòng đó
                List<EmployeeEntity> leads = employeeRepository
                        .findByDepartment_IdAndEmployeeAccount_Role(departmentId, "LEAD");
                for (EmployeeEntity lead : leads) {
                    recipientIds.add(lead.getId());
                }
                break;
            }
            case "LEAD": {
                // Trưởng phòng -> Gửi cho Quản lý (MANAGER) của phòng đó
                ManagerDepartmentEntity managerDept = employeeEntity.getDepartment().getManagerDepartment();
                if (managerDept != null && managerDept.getEmployee() != null) {
                    recipientIds.add(managerDept.getEmployee().getId());
                }
                break;
            }
            case "MANAGER": {
                // Quản lý -> Gửi cho ADMIN
                List<EmployeeEntity> admins = employeeRepository.findByEmployeeAccount_Role("ADMIN");
                for (EmployeeEntity admin : admins) {
                    recipientIds.add(admin.getId());
                }
                break;
            }
        }

        // Gửi thông báo đến những người quản lý tương ứng
        if (!recipientIds.isEmpty()) {
            LeaveManagementDTO notifyDTO = leaveManagementConverter.toDTO(leaveManagementEntity);
            for (Integer recipientId : recipientIds) {
                simpMessagingTemplate.convertAndSend("/topic/leaves/" + recipientId, notifyDTO);
            }
        }
    }

    @Override
    public void updateLeave(Integer leaveId) {
        LeaveManagementEntity leaveManagementEntity = leaveManagementRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));
        leaveManagementEntity.setApprovalStatus("APPROVED");
        leaveManagementRepository.save(leaveManagementEntity);

        // Gửi thông báo lại cho nhân viên (requester)
        try {
            LeaveManagementDTO notifyDTO = leaveManagementConverter.toDTO(leaveManagementEntity);
            Integer requesterId = leaveManagementEntity.getEmployee().getId();
            simpMessagingTemplate.convertAndSend("/topic/leaves/" + requesterId, notifyDTO);
        } catch (Exception e) {
            System.err.println("Websocket error: " + e.getMessage());
        }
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
        return leaves != null ? leaves.stream().map(leaveManagementConverter::toDTO).collect(Collectors.toList())
                : new ArrayList<>();
    }

    @Override
    public List<LeaveManagementDTO> getLeavesByEmployeeId(Integer employeeId) {
        List<LeaveManagementEntity> leaves = leaveManagementRepository.findByEmployeeId(employeeId);
        return leaves.stream().map(leaveManagementConverter::toDTO).collect(Collectors.toList());
    }

}