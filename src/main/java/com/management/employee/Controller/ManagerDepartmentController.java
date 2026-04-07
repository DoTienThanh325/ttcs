package com.management.employee.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.ManagerDepartmentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class ManagerDepartmentController {
    @Autowired
    private ManagerDepartmentService managerDepartmentService;

    @GetMapping("/manager/department-list")
    public ResponseEntity<?> getDepartmentList(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            if(!employeeAccountEntity.getRole().equals("MANAGER")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("You do not have permission to access this feature.");
            }

            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            return ResponseEntity.ok(managerDepartmentService.findDepartmentList(employeeId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }
    
}
