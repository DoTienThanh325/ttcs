package com.management.employee.Controller;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.model.EmployeeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.model.EmployeeAccountLoginDTO;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;


@RestController
@RequestMapping("/employee-accounts") 
public class EmployeeAccountController {
    @Autowired
    private EmployeeAccountService employeeAccountService;

    @GetMapping
    public EmployeeDTO viewProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new RuntimeException("Người dùng chưa được xác thực");
            }

            EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) authentication.getPrincipal();
            Integer employeeId = employeeAccount.getId();

            return employeeAccountService.viewProfile(employeeId);

        } catch (Exception e) {
            return new EmployeeDTO();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> Login(@Valid @RequestBody EmployeeAccountLoginDTO loginRequest) {
        try {
            String token = employeeAccountService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody Map<String, String> request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Người dùng chưa được xác thực");
            }

            EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) authentication.getPrincipal();
            Integer employeeId = employeeAccount.getId();

            employeeAccountService.changePassword(employeeId, request);

            return ResponseEntity.ok("Mật khẩu đã được thay đổi thành công");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/change-avatar")
    public ResponseEntity<String> changeAvatar(@RequestBody Map<String, String> request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Người dùng chưa được xác thực");
            }

            EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) authentication.getPrincipal();
            Integer employeeId = employeeAccount.getId();

            String avatarUrl = request.get("avatarUrl");

            if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Đường dẫn avatar không được để trống");
            }

            employeeAccountService.changeAvatar(employeeId, avatarUrl);

            return ResponseEntity.ok("Cập nhật avatar thành công");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/update-info")
    public ResponseEntity<String> updateInfo(@RequestBody EmployeeDTO request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Người dùng chưa được xác thực");
            }

            EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) authentication.getPrincipal();
            Integer employeeId = employeeAccount.getId();

            employeeAccountService.updateInfo(employeeId, request);

            return ResponseEntity.ok("Cập nhật thông tin nhân viên thành công");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
