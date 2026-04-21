package com.management.employee.Converter;

import org.springframework.stereotype.Component;

import com.management.employee.Entity.TimesheetManagementEntity;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.TimesheetManagementDTO;

@Component
public class TimesheetManagementConverter {
    public TimesheetManagementDTO convertToDTO(TimesheetManagementEntity timesheetManagementEntity) {
        EmployeeHomeAdminDTO employeeHomeAdminDTO = EmployeeHomeAdminDTO.builder()
                .id(timesheetManagementEntity.getEmployee().getId())
                .name(timesheetManagementEntity.getEmployee().getName())
                .phoneNumber(timesheetManagementEntity.getEmployee().getPhoneNumber())
                .department(timesheetManagementEntity.getEmployee().getDepartment() != null
                        ? timesheetManagementEntity.getEmployee().getDepartment().getName()
                        : "N/A")
                .job(timesheetManagementEntity.getEmployee().getJob() != null
                        ? timesheetManagementEntity.getEmployee().getJob().getJobName()
                        : "N/A")
                .email(timesheetManagementEntity.getEmployee().getEmail())
                .build();

        return TimesheetManagementDTO.builder()
                .employee(employeeHomeAdminDTO)
                .date(DateFormatter.formatToVietnamese(timesheetManagementEntity.getDate()))
                .timeIn(timesheetManagementEntity.getTimeIn() != null ? timesheetManagementEntity.getTimeIn().toString()
                        : null)
                .timeOut(timesheetManagementEntity.getTimeOut() != null
                        ? timesheetManagementEntity.getTimeOut().toString()
                        : null)
                .attendanceStatus(timesheetManagementEntity.getAttendanceStatus())
                .build();
    }
}
