package com.management.employee.model;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeSignUpDTO {
    private String name;
    private String birthday;
    private String gender;
    private String email;
    private String phoneNumber;
    private String address;
    private Integer departmentId;
    private Integer jobId;
    private String startContractDate;
    private String endContractDate;
    private Double basicSalary;
}
