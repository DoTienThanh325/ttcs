package com.management.employee.Controller;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.DependentService;
import com.management.employee.model.EmployeeDependentsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<?> addDependent(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity, @RequestBody List<EmployeeDependentsDTO> dependents) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            dependentService.addDependent(employeeId, dependents);

            return ResponseEntity.ok("Dependent added successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
