package com.management.employee.Controller;

import com.management.employee.Entity.EmployeeAccountEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.model.EmployeeAccountLoginDTO;

import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/employee-accounts")
public class EmployeeAccountController {
    @Autowired
    private EmployeeAccountService employeeAccountService;

    @PostMapping("/login")
    public ResponseEntity<String> Login(@Valid @RequestBody EmployeeAccountLoginDTO loginRequest) {
        try {
            String token = employeeAccountService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PatchMapping("/logout")
    public ResponseEntity<String> logout(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();
            employeeAccountService.logout(employeeId);
            return ResponseEntity.ok("Logout successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody Map<String, String> request) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            employeeAccountService.changePassword(employeeId, request);

            return ResponseEntity.ok("Password changed successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/change-avatar")
    public ResponseEntity<String> changeAvatar(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody Map<String, String> request) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            String avatarUrl = request.get("avatarUrl");

            if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Avatar URL must not be empty");
            }

            employeeAccountService.changeAvatar(employeeId, avatarUrl);

            return ResponseEntity.ok("Avatar updated successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        if (employeeAccountEntity == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
        }
        Map<String, Object> response = new HashMap<>();
        response.put("employeeId", employeeAccountEntity.getEmployee().getId());
        response.put("username", employeeAccountEntity.getUsername());
        response.put("role", employeeAccountEntity.getRole());
        response.put("name", employeeAccountEntity.getEmployee().getName());
        response.put("avatarUrl", employeeAccountEntity.getAvatarUrl());
        return ResponseEntity.ok(response);
    }

}
