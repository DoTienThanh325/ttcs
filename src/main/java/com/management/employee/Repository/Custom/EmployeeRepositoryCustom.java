package com.management.employee.Repository.Custom;

import java.util.*;

import com.management.employee.Entity.EmployeeEntity;

public interface EmployeeRepositoryCustom {
    List<EmployeeEntity> findByNameAndDepartment(String name, String department);
} 
