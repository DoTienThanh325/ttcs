package com.management.employee.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.management.employee.Service.InsuranceService;
import com.management.employee.model.InsuranceDTO;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/insurance")
public class InsuranceController {
    @Autowired
    private InsuranceService insuranceService;

    @GetMapping("/all")
    public ResponseEntity<List<InsuranceDTO>> getInsurance() {
        return ResponseEntity.ok(insuranceService.findAll());
    }

    @PostMapping("/add")
    public ResponseEntity<String> addInsurance(@RequestBody InsuranceDTO insuranceDTO) {
        insuranceService.addInsurance(insuranceDTO);
        return ResponseEntity.ok("Thêm bảo hiểm thành công");
    }

}
