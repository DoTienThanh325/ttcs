package com.management.employee.Service.Impl;

import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.EmployeeInsuranceEntity;
import com.management.employee.Entity.InsuranceEntity;
import com.management.employee.Repository.EmployeeInsuranceRepository;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Repository.InsuranceRepository;
import com.management.employee.Service.EmployeeInsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmployeeInsuranceServiceImpl implements EmployeeInsuranceService {
    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    InsuranceRepository insuranceRepository;

    @Autowired
    EmployeeInsuranceRepository employeeInsuranceRepository;

    @Override
    public void addInsurance(Integer employeeId, Map<String, List<Integer>> request) {
        EmployeeEntity employee =  employeeRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));
        List<InsuranceEntity> insurances = employee.getInsurances();

        if (request == null) {
            throw new RuntimeException("ID bảo hiểm không được để trống");
        }

        for (Integer insuranceId : request.get("insuranceIds")) {
            InsuranceEntity insurance = insuranceRepository.findById(insuranceId).orElseThrow(() -> new RuntimeException("Không tìm thấy bảo hiểm với ID: " + insuranceId));
            if (insurances.contains(insurance)) {
                throw new RuntimeException("Nhân viên đã có bảo hiểm với ID: " + insuranceId);
            }

            EmployeeInsuranceEntity employeeInsurance = new EmployeeInsuranceEntity();
            employeeInsurance.setEmployee(employee);
            employeeInsurance.setInsurance(insurance);

            employeeInsuranceRepository.save(employeeInsurance);

            insurances.add(insurance);
            employeeRepository.save(employee);
        }

    }
}
