package com.management.employee.Service;

import java.util.*;

import com.management.employee.model.InsuranceDTO;

public interface InsuranceService {
    List<InsuranceDTO> findAll();
    void addInsurance(InsuranceDTO insuranceDTO);
}
