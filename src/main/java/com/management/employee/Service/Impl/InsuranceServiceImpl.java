package com.management.employee.Service.Impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.InsuranceConverter;
import com.management.employee.Entity.InsuranceEntity;
import com.management.employee.Repository.InsuranceRepository;
import com.management.employee.Service.InsuranceService;
import com.management.employee.model.InsuranceDTO;

@Service
public class InsuranceServiceImpl implements InsuranceService {
    @Autowired
    private InsuranceRepository insuranceRepository;

    @Autowired
    private InsuranceConverter insuranceConverter;

    @Override
    public List<InsuranceDTO> findAll() {
        List<InsuranceEntity> insuranceEntities = insuranceRepository.findAll();
        List<InsuranceDTO> insurances = insuranceEntities.stream()
                .map(insuranceEntity -> {
                    return insuranceConverter.convertToDTO(insuranceEntity);
                })
                .collect(Collectors.toList());
        return insurances;
    }

    @Override
    public void addInsurance(InsuranceDTO insuranceDTO) {
        InsuranceEntity insuranceEntity = new InsuranceEntity();
        insuranceEntity.setInsuranceName(insuranceDTO.getInsuranceName());
        insuranceRepository.save(insuranceEntity);
    }

}
