package com.management.employee.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeHomeAdminDTO {
    private Integer id;
    private String name;
    private String phoneNumber;
    private String address;
    private String department;
    private String job;
    private String status;
    private String email;
    private String avatarUrl;
}
