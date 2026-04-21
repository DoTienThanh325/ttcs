package com.management.employee.Controller;

import java.util.*;

import com.management.employee.Entity.EmployeeAccountEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.management.employee.Enum.JobEnum;
import com.management.employee.Service.*;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;

@RestController
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    // Danh sách hiển thị các tài khoản nhân viên online
    @GetMapping("/admin/employee")
    public List<EmployeeHomeAdminDTO> getEmployeeAccountOnline(
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        return employeeService.findByStatus(employeeAccountEntity.getEmployee().getId());
    }

    // Tìm kiếm nhân viên theo tên và phòng ban (có thể bỏ để dùng frontend làm)
    @GetMapping("/admin/employee/")
    public List<EmployeeHomeAdminDTO> getEmployeeAccountByDepartmentAndName(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "department", required = false) String department) {
        return employeeService.findByNameAndDepartment(name, department);
    }

    // Hiển thị danh sách nhân viên theo phòng
    @GetMapping("/employee/department/{departmentId}")
    public List<EmployeeHomeAdminDTO> getEmployeeByDepartment(@PathVariable Integer departmentId) {
        return employeeService.findByDepartment_Id(departmentId);
    }

    // Hiển thị danh sách trưởng phòng | giám đốc bộ phận
    @GetMapping("/admin/lead-manager/{jobName}")
    public List<EmployeeHomeAdminDTO> getEmployeeByJob(@PathVariable String jobName) {
        return employeeService.findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(
                JobEnum.valueOf(jobName).getJobName(), JobEnum.CEO.getJobName());
    }

    // Tra cứu thông tin nhân viên thông qua Id
    @GetMapping("/employee/info/{id}")
    public EmployeeDTO getEmployeeById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }

    // Xóa nhân viên
    @DeleteMapping("/employee/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Integer id,
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            if (employeeAccountEntity.getRole().equals("STAFF")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("User does not have permission to perform this action");
            }
            employeeService.deleteEmployee(id);
            return ResponseEntity.ok("Employee deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // Thêm nhân viên
    @PostMapping("/admin/create-employee")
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

    // Cập nhật, chỉnh sửa thông tin cá nhân
    @PatchMapping("/update-info")
    public ResponseEntity<String> updateInfo(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody EmployeeDTO request) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            employeeService.updateInfo(employeeId, request);

            return ResponseEntity.ok("Employee information updated successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // Nhân viên đăng ký bảo hiểm
    @PostMapping("/employee/insurance/add")
    public ResponseEntity<?> addInsurance(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @RequestBody Map<String, List<Integer>> request) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            employeeService.addInsurance(employeeId, request);

            return ResponseEntity.ok("Insurance added successfully");

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // Người dùng xem profile thông tin của mình
    @GetMapping("/employee/info")
    public ResponseEntity<?> viewProfile(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            Integer employeeId = employeeAccountEntity.getEmployee().getId();

            return ResponseEntity.ok(employeeService.viewProfile(employeeId));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Danh sách nhân viên thuộc quản lí của leader (trưởng phòng)
    @GetMapping("/leader/employee-list")
    public ResponseEntity<?> getEmployeeList(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }

            return ResponseEntity.ok(employeeService.findByDepartment(employeeAccountEntity));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Chỉnh sửa thông tin nhân viên (công việc, phòng ban, lương cơ bản)
    @PatchMapping("/change/employee-info/{employeeId}")
    public ResponseEntity<?> updateEmployeeInfo(@RequestBody Map<String, String> infoChanged,
            @PathVariable Integer employeeId, @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            if (employeeAccountEntity.getRole().equals("STAFF")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("User does not have permission to perform this action");
            }
            employeeService.changeEmployeeInfo(infoChanged, employeeId);
            return ResponseEntity.ok("Employee information changed successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Lấy danh sách nhân viên có thể giao việc theo role
    // ADMIN → giám đốc bộ phận (MANAGER)
    // MANAGER → trưởng phòng (LEAD) trong department mình quản lý
    // LEAD → nhân viên (STAFF) trong phòng mình
    @GetMapping("/employee/assignable")
    public ResponseEntity<?> getAssignableEmployees(
            @AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            String role = employeeAccountEntity.getRole();
            if (role.equals("STAFF")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Nhân viên không có quyền giao việc");
            }
            return ResponseEntity
                    .ok(employeeService.getAssignableEmployees(employeeAccountEntity.getEmployee().getId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }

    // Lấy danh sách nhân viên đã được giao việc
    @GetMapping("/employee/assigned-tasks/{taskId}")
    public ResponseEntity<?> getAssignedTasks(@AuthenticationPrincipal EmployeeAccountEntity employeeAccountEntity,
            @PathVariable Integer taskId) {
        try {
            if (employeeAccountEntity == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated");
            }
            String role = employeeAccountEntity.getRole();
            if (role.equals("STAFF")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Nhân viên không có quyền xem danh sách nhân viên đã được giao việc");
            }
            return ResponseEntity.ok(employeeService.getAssignedTasks(taskId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while loading data: " + e.getMessage());
        }
    }
}
