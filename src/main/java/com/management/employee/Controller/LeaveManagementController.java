package com.management.employee.Controller;

import org.springframework.web.bind.annotation.*;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.LeaveManagementService;
import com.management.employee.model.LeaveManagementDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
public class LeaveManagementController {

    @Autowired
    private LeaveManagementService leaveManagementService;

    // Nhân viên nộp đơn xin nghỉ
    @PostMapping("/employee/apply-leave")
    public ResponseEntity<?> createLeave(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody LeaveManagementDTO leaveManagementDTO) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();
            leaveManagementService.createLeave(leaveManagementDTO, employeeId);
            return ResponseEntity.ok("Leave applied successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Duyệt đơn xin nghỉ
    @PatchMapping("/update-leave")
    public ResponseEntity<?> updateLeave(@RequestParam(name = "leaveId") Integer leaveId) {
        try {
            leaveManagementService.updateLeave(leaveId);
            return ResponseEntity.ok("Leave updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Lead / Manager / Admin xem danh sách đơn xin nghỉ theo phân quyền
    @GetMapping("/leaves")
    public ResponseEntity<?> getLeaves(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            return ResponseEntity.ok(leaveManagementService.getLeaves(employeeAccountEntity));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Nhân viên xem danh sách đơn xin nghỉ của mình
    @GetMapping("/employee/leaves")
    public ResponseEntity<?> getLeavesByEmployeeId(
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();
            return ResponseEntity.ok(leaveManagementService.getLeavesByEmployeeId(employeeId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }
}
