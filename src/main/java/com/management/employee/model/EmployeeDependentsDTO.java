package com.management.employee.model;

import lombok.AllArgsConstructor;
import lombok.*;

@Data
@NoArgsConstructor // Bắt buộc phải có cái này cho ModelMapper
@AllArgsConstructor
public class EmployeeDependentsDTO {
    private String name;
    private String relationship;
    private String birthday;
    private String deductionStartDate;
    private String deductionEndDate;
}
