package com.management.employee.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetManagementDTO {
    private EmployeeHomeAdminDTO employee;
    private String date;
    private String timeIn;
    private String timeOut;
    private String attendanceStatus;
}
