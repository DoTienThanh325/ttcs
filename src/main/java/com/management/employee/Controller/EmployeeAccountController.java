package com.management.employee.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.model.EmployeeAccountLoginDTO;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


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
}
