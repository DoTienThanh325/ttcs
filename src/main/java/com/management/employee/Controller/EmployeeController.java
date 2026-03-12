package com.management.employee.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.management.employee.Enum.JobEnum;
import com.management.employee.Service.*;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;



@RestController
@RequestMapping("/admin")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/nhan-vien")
    public List<EmployeeHomeAdminDTO> getEmployeeAccountOnline() {
        return employeeService.findByStatus();
    }

    @GetMapping("/nhan-vien/")
    public List<EmployeeHomeAdminDTO> getEmployeeAccountByDepartmentAndName(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "department", required = false) String department) {
        return employeeService.findByNameAndDepartment(name, department);
    }

    @GetMapping("/nhan-vien/phong-ban/{departmentId}")
    public List<EmployeeHomeAdminDTO> getEmployeeByDepartment(@PathVariable Integer departmentId) {
        return employeeService.findByDepartment_Id(departmentId);
    }

    @GetMapping("/nhan-vien/quan-ly/{jobName}")
    public List<EmployeeHomeAdminDTO> getEmployeeByJob(@PathVariable String jobName) {
        return employeeService.findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(JobEnum.valueOf(jobName).getJobName(), JobEnum.CEO.getJobName());
    }

    @GetMapping("/nhan-vien/thong-tin/{id}")
    public EmployeeDTO getEmployeeById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }
    
    @PostMapping("/tao-nhan-vien")
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeSignUpDTO employeeSignUpDTO) {
        try {
            employeeService.createEmployee(employeeSignUpDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body("Employee created successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: " + e.getMessage());
        }
    }
    
    
}
