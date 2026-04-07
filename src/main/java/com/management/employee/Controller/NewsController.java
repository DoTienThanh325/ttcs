package com.management.employee.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Service.NewsService;
import com.management.employee.model.NewsDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class NewsController {
    @Autowired
    private NewsService newsService;

    @PostMapping("/admin/make-news")
    public ResponseEntity<?> createNews(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody NewsDTO newsDTO) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            if (!employeeAccountEntity.getRole().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("You do not have permission to access this feature.");
            }

            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            newsService.createNews(newsDTO, employeeId);
            return ResponseEntity.ok("News created successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    @GetMapping("/news-list")
    public ResponseEntity<?> getNewsList(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            return ResponseEntity.ok(newsService.findNewsList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

}
