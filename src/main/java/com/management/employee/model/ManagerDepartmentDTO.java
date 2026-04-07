package com.management.employee.model;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManagerDepartmentDTO {
    private Integer departmentId;
    private String departmentName;
}
