package com.management.employee.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.management.employee.Entity.*;
import com.management.employee.Enum.JobEnum;
import com.management.employee.Service.*;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/admin/nhan-vien")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public List<EmployeeHomeAdminDTO> getEmployeeAccountOnline() {
        return employeeService.findByStatus();
    }

    @GetMapping("/")
    public List<EmployeeHomeAdminDTO> getEmployeeAccountByDepartmentAndName(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "department", required = false) String department) {
        return employeeService.findByNameAndDepartment(name, department);
    }

    @GetMapping("/phong-ban/{departmentId}")
    public List<EmployeeHomeAdminDTO> getEmployeeByDepartment(@PathVariable Integer departmentId) {
        return employeeService.findByDepartment_Id(departmentId);
    }

    @GetMapping("/quan-ly/{jobName}")
    public List<EmployeeHomeAdminDTO> getEmployeeByJob(@PathVariable String jobName) {
        return employeeService.findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(JobEnum.valueOf(jobName).getJobName(), JobEnum.CEO.getJobName());
    }

    @GetMapping("/thong-tin/{id}")
    public EmployeeDTO getEmployeeById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }
    

}
