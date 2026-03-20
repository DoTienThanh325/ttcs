package com.management.employee.Controller;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.DependentService;
import com.management.employee.model.EmployeeDependentsDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dependents")
public class DependentsController {
    @Autowired
    DependentService dependentService;

    @PostMapping("/add")
    public ResponseEntity<?> addDependent(@RequestBody List<EmployeeDependentsDTO> dependents) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Người dùng chưa được xác thực");
            }

            EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) authentication.getPrincipal();
            Integer employeeId = employeeAccount.getId();

            dependentService.addDependent(employeeId, dependents);

            return ResponseEntity.ok("Thêm người phụ thuộc thành công");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
