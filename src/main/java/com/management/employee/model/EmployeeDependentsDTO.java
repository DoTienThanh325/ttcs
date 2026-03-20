package com.management.employee.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor  // Bắt buộc phải có cái này cho ModelMapper
@AllArgsConstructor
public class EmployeeDependentsDTO {
    private String name;
    private String relationship;
    private String birthday;
}
