package com.management.employee.Service.Impl;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.TimesheetManagementConverter;
import com.management.employee.Entity.TimesheetManagementEntity;
import com.management.employee.Repository.TimesheetManagementRepository;
import com.management.employee.Service.TimesheetManagementService;
import com.management.employee.model.TimesheetManagementDTO;

@Service
public class TimesheetManagementServiceImpl implements TimesheetManagementService {
    @Autowired
    private TimesheetManagementRepository timesheetManagementRepository;

    @Autowired
    private TimesheetManagementConverter timesheetManagementConverter;

    @Override
    public List<TimesheetManagementDTO> getTimesheetByEmployeeIds(List<Integer> employeeIds) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDate today = LocalDate.now();
        List<TimesheetManagementEntity> entities = timesheetManagementRepository.findByEmployeeIdInAndDate(employeeIds,
                today);

        return entities.stream()
                .map(timesheetManagementConverter::convertToDTO)
                .collect(Collectors.toList());
    }

}
