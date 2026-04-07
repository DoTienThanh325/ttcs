package com.management.employee.Service.Impl;

import java.util.Map;
import java.util.Optional;

import com.management.employee.Converter.EmployeeConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.management.employee.Entity.DepartmentEntity;
import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Entity.JobEntity;
import com.management.employee.Repository.DepartmentRepository;
import com.management.employee.Repository.EmployeeAccountRepository;
import com.management.employee.Repository.JobRepository;
import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.Utils.*;
import com.management.employee.model.EmployeeSignUpDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeAccountServiceImpl implements EmployeeAccountService {
    @Autowired
    EmployeeConverter employeeConverter;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private final EmployeeAccountRepository employeeAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Override
    public String login(String username, String password) throws Exception {
        Optional<EmployeeAccountEntity> optionalEmployeeAccount = employeeAccountRepository.findByUsername(username);
        if (optionalEmployeeAccount.isEmpty()) {
            throw new Exception("Invalid username or password");
        }
        EmployeeAccountEntity employeeAccount = optionalEmployeeAccount.get();
        String employeePassword = employeeAccount.getPassword();
        if (!passwordEncoder.matches(password, employeePassword)) {
            throw new Exception("Invalid username or password");
        }
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username,
                password, employeeAccount.getAuthorities());
        employeeAccount.setStatus("ONLINE");
        employeeAccountRepository.save(employeeAccount);
        
        if (employeeAccount.getEmployee() != null) {
            try {
                simpMessagingTemplate.convertAndSend("/topic/online-employees", 
                    employeeConverter.convertToHomeAdminDTO(employeeAccount.getEmployee()));
            } catch (Exception e) {
                System.err.println("Websocket error: " + e.getMessage());
            }
        }
        
        authenticationManager.authenticate(authenticationToken);
        return jwtTokenUtil.generateToken(employeeAccount);
    }

    @Override
    public EmployeeAccountEntity createEmployeeAccount(EmployeeSignUpDTO employeeSignUpDTO) {
        // 1. Lấy tên từ DTO
        String fullName = employeeSignUpDTO.getName();
        // 2. Chặn đứng ngay lập tức nếu tên bị bỏ trống (Null hoặc chỉ có khoảng trắng)
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name must not be empty!");
        }
        // 3. Xóa dấu tiếng Việt
        String rawName = StringUtils.removeAccents(fullName);
        System.out.println(rawName);
        // 4. Đảm bảo hàm removeAccents không trả về kết quả lỗi
        if (rawName == null) {
            throw new RuntimeException("An error occurred while processing the employee name!");
        }
        // 5. Tạo username (Lúc này rawName chắc chắn có dữ liệu, sẽ không bao giờ văng
        // lỗi)
        String username = rawName.replaceAll("\\s+", "").toLowerCase();
        System.out.println(username);

        int counter = 1;

        while (true) {
            String suffix = String.format("%03d", counter);
            String checkUsername = username + suffix; // Sinh ra: dotienthanh001, dotienthanh002...

            // 1. Dùng findByUsername trả về Optional
            Optional<EmployeeAccountEntity> accountOpt = employeeAccountRepository.findByUsername(checkUsername);

            // 2. Check xem Entity có tồn tại bên trong Optional không
            if (accountOpt.isEmpty()) {
                // Nếu isEmpty() là true -> Chưa có ai dùng username này trong DB
                username = checkUsername; // Chốt cái tên này
                break; // Thoát vòng lặp
            }

            // Nếu đã có người dùng, tăng biến đếm lên và quay lại vòng lặp
            counter++;
        }

        String[] arr = employeeSignUpDTO.getBirthday().split("/");
        String password = String.format("%02d", Integer.parseInt(arr[0])) + String.format("%02d", Integer.parseInt(arr[1])) + arr[2];
        String encodedPassword = passwordEncoder.encode(password);

        JobEntity jobEntity = jobRepository.findById(employeeSignUpDTO.getJobId()).orElseThrow(
                () -> new RuntimeException("Job not found with ID: " + employeeSignUpDTO.getJobId()));

        DepartmentEntity departmentEntity = departmentRepository.findById(employeeSignUpDTO.getDepartmentId())
                .orElseThrow(
                        () -> new RuntimeException("Deparment not found with ID: " + employeeSignUpDTO
                                .getDepartmentId()));

        String job = jobEntity != null ? jobEntity.getJobName().trim() : "";
        String department = departmentEntity != null ? departmentEntity.getName().trim() : "";
        String role = "STAFF";

        String deptLower = department.toLowerCase();
        String jobLower = job.toLowerCase();

        if (deptLower.equals("ban lãnh đạo")) {
            role = "ADMIN";
        } else if (deptLower.equals("ban giám đốc")) {
            role = "MANAGER";
        } else if (jobLower.contains("trưởng phòng")) {
            role = "LEAD";
        }

        EmployeeAccountEntity employeeAccount = EmployeeAccountEntity.builder()
                .username(username)
                .password(encodedPassword)
                .status("OFFLINE")
                .role(role)
                .build();

        return employeeAccount;
    }

    @Override
    public void changeAvatar(Integer employeeId, String avatarUrl){
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElse(null);
        if (employeeAccount == null) {
            throw new RuntimeException("Employee account not found with ID: " + employeeId);
        }
        else if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Avatar URL must not be empty!");
        }
        employeeAccount.setAvatarUrl(avatarUrl);;
        employeeAccountRepository.save(employeeAccount);
    }

    @Override
    public void changePassword(Integer employeeId, Map<String, String> request) {
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Employee account not found with ID: " + employeeId));

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Current password must not be empty!");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password must not be empty!");
        }

        if (!passwordEncoder.matches(currentPassword, employeeAccount.getPassword())) {
            throw new RuntimeException("Current password is incorrect!");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        employeeAccount.setPassword(encodedNewPassword);
        employeeAccountRepository.save(employeeAccount);
    }
}
