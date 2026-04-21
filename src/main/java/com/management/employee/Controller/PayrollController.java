package com.management.employee.Controller;

import java.util.*;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.PayrollService;

@RestController
@RequestMapping("/employee/payroll")
public class PayrollController {
    @Autowired
    private PayrollService payrollService;

    @GetMapping("")
    public ResponseEntity<?> getPayroll(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            return ResponseEntity.ok(payrollService.findByEmployeeId(employeeId));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "Error: " + e.getMessage()));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPayroll(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody Map<String, String> requestBody) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            Integer employeeId = Integer.parseInt(requestBody.get("employeeId"));
            Double monthlyBonus = Double.parseDouble(requestBody.get("monthlyBonus"));
            payrollService.createPayroll(employeeId, monthlyBonus);
            return ResponseEntity.ok(Collections.singletonMap("message", "Payroll created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "Error: " + e.getMessage()));
        }
    }
}
