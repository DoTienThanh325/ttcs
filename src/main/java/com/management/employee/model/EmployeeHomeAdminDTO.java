package com.management.employee.model;

import lombok.Data;

@Data
public class EmployeeHomeAdminDTO {
    private Integer id;
    private String name;
    private String phoneNumber;
    private String address;
    private String department;
    private String job;
    private String status;
}
