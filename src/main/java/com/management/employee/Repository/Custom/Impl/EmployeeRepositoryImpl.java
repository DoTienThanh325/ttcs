package com.management.employee.Repository.Custom.Impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Repository.Custom.EmployeeRepositoryCustom;

import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class EmployeeRepositoryImpl implements EmployeeRepositoryCustom {
    @PersistenceContext
    private final EntityManager entityManager;

    @Override
    public List<EmployeeEntity> findByNameAndDepartment(String name, String department) {
        StringBuilder sql = new StringBuilder(" SELECT e.* FROM employee e ");
        if (department != null && !department.isEmpty()) {
            sql.append(" join department d on d.id = e.department_id WHERE d.name LIKE " + "'%" + department + "%' ");
        }
        if (name != null && !name.isEmpty()) {
            sql.append(" AND e.name LIKE " + "'%" + name + "%' ");
        }
        Query query = entityManager.createNativeQuery(sql.toString(), EmployeeEntity.class);
        @SuppressWarnings("unchecked")
        List<EmployeeEntity> employeeEntities = query.getResultList();
        return employeeEntities;
    }
}
