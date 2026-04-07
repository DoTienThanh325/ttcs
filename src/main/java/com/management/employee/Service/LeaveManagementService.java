package com.management.employee.Service;

import java.util.List;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.LeaveManagementDTO;

public interface LeaveManagementService {
    void createLeave(LeaveManagementDTO leaveManagementDTO, Integer employeeId);

    void updateLeave(Integer leaveId);

    List<LeaveManagementDTO> getLeaves(EmployeeAccountEntity account);

    List<LeaveManagementDTO> getLeavesByEmployeeId(Integer employeeId);
}
