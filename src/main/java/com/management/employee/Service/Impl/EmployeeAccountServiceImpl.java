package com.management.employee.Service.Impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Repository.EmployeeAccountRepository;
import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.Utils.*;
import com.management.employee.model.EmployeeSignUpDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeAccountServiceImpl implements EmployeeAccountService {
    private final EmployeeAccountRepository employeeAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;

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

        authenticationManager.authenticate(authenticationToken);
        return jwtTokenUtil.generateToken(employeeAccount);
    }

    @Override
    public EmployeeAccountEntity createEmployeeAccount(EmployeeSignUpDTO employeeSignUpDTO) {
        // 1. Lấy tên từ DTO
        String fullName = employeeSignUpDTO.getName();
        // 2. Chặn đứng ngay lập tức nếu tên bị bỏ trống (Null hoặc chỉ có khoảng trắng)
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhân viên không được để trống!");
        }
        // 3. Xóa dấu tiếng Việt
        String rawName = StringUtils.removeAccents(fullName);
        System.out.println(rawName);
        // 4. Đảm bảo hàm removeAccents không trả về kết quả lỗi
        if (rawName == null) {
            throw new RuntimeException("Đã xảy ra lỗi khi xử lý tên tiếng Việt!");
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

        String job = employeeSignUpDTO.getJob() != null ? employeeSignUpDTO.getJob().trim() : "";
        String department = employeeSignUpDTO.getDepartment() != null ? employeeSignUpDTO.getDepartment().trim() : "";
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

}
