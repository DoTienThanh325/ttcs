package com.management.employee.Service;

import java.util.List;
import java.util.Map;

public interface EmployeeInsuranceService {
    void addInsurance(Integer employeeId, Map<String, List<Integer>> request);
}
