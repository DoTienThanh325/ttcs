package com.management.employee.Controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Service.TimesheetManagementService;

@RestController
@RequestMapping("/api/timesheet")
public class TimesheetManagementController {
    @Autowired
    private TimesheetManagementService timesheetManagementService;

    @PostMapping("/employee")
    public ResponseEntity<?> getTimesheetByEmployeeId(@RequestBody Map<String, List<Integer>> requestBody) {
        if (requestBody == null || requestBody.get("employeeIds") == null) {
            return ResponseEntity.badRequest().body("employeeIds is required");
        }

        List<Integer> ids = requestBody.get("employeeIds");
        return ResponseEntity.ok(timesheetManagementService.getTimesheetByEmployeeIds(ids));
    }
}
