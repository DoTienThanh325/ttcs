package com.management.employee.Repository;

import java.time.LocalDate;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.TimesheetManagementEntity;

public interface TimesheetManagementRepository extends JpaRepository<TimesheetManagementEntity, Integer> {
    TimesheetManagementEntity findByEmployeeIdAndDate(Integer employeeId, LocalDate date);

    List<TimesheetManagementEntity> findByEmployeeIdInAndDate(List<Integer> employeeIds, LocalDate date);
}
