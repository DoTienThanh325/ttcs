package com.management.employee.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeAccountDTO {
    private Integer employeeId;
    private String username;
    private String password;
    private String role;
    private String avatar_url;
    private String status;
}
