package com.management.employee.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.EducationLevelService;
import com.management.employee.model.EducationLevelDTO;
import org.springframework.web.bind.annotation.GetMapping;  

@RestController
@RequestMapping("/api/education-level")
public class EducationLevelController {
    @Autowired
    private EducationLevelService educationLevelService;

    @PostMapping("/add")
    public ResponseEntity<String> addEducationLevel(@RequestBody EducationLevelDTO educationLevelDTO,
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();
            educationLevelService.addEducationLevel(educationLevelDTO, employeeId);
            return ResponseEntity.ok("Education level added successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/all-by-employee")
    public ResponseEntity<?> getAllEducationLevelsByEmployee(
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();
            return ResponseEntity.ok(educationLevelService.findByEmployeeId(employeeId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

}
