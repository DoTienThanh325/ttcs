package com.management.employee.model;

import lombok.*;
import java.util.*;

@Data
public class EmployeeDTO {
    private Integer id;
    private String name;
    private String birthday;
    private String gender;
    private String email;
    private String phoneNumber;
    private String address;
    private String department;
    private String job;
    private String avatarUrl;
    private Double basicSalary;
    private List<EducationLevelDTO> educationLevelList;
    private List<EmployeeDependentsDTO> dependentsList;
    private String startContractDate;
    private String endContractDate;
    private List<String> insurances;
}
