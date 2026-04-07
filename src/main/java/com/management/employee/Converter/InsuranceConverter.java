package com.management.employee.Converter;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.management.employee.Entity.InsuranceEntity;
import com.management.employee.model.InsuranceDTO;

@Component
public class InsuranceConverter {
    @Autowired
    private ModelMapper modelMapper;

    public InsuranceDTO convertToDTO(InsuranceEntity insuranceEntity) {
        InsuranceDTO insuranceDTO = modelMapper.map(insuranceEntity, InsuranceDTO.class);
        return insuranceDTO;
    }
}
