package com.management.employee.Service;
import java.util.*;

import com.management.employee.model.TimesheetManagementDTO;

public interface TimesheetManagementService {
    List<TimesheetManagementDTO> getTimesheetByEmployeeIds(List<Integer> employeeIds);
}
