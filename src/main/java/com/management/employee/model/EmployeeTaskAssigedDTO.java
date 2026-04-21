package com.management.employee.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeTaskAssigedDTO {
    private String employeeName;
    private String jobName;
    private String departmentName;
    private String assignedDate;
    private String personalStatus;
    private String completedDate;
    private String submitUrl;
}
