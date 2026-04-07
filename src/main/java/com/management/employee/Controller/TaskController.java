package com.management.employee.Controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.TaskService;
import com.management.employee.model.TaskDTO;

@RestController
@RequestMapping("/api/task")
public class TaskController {
    @Autowired
    private TaskService taskService;

    @PostMapping("/create")
    public ResponseEntity<?> createTask(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody TaskDTO taskDTO) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            taskService.createTask(employeeId, taskDTO);

            return ResponseEntity.ok("Task created successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllTasks(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            List<TaskDTO> taskDTOs = taskService.getAllTasks(employeeId);

            return ResponseEntity.ok(taskDTOs);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/update")
    public ResponseEntity<?> updateTask(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody Map<String, String> requestBody) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            taskService.updateTask(employeeId, requestBody);

            return ResponseEntity.ok("Task updated successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
