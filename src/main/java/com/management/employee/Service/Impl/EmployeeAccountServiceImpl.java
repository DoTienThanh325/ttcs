package com.management.employee.Service.Impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

import ch.qos.logback.core.util.StringUtil;
import com.management.employee.Converter.EmployeeConverter;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.model.EmployeeDTO;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Autowired
    EmployeeConverter employeeConverter;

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

    @Override
    public void changeAvatar(Integer employeeId, String avatarUrl){
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElse(null);
        if (employeeAccount == null) {
            throw new RuntimeException("Không tìm thấy tài khoản nhân viên với ID: " + employeeId);
        }
        else if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("URL ảnh đại diện không được để trống!");
        }
        employeeAccount.setAvatarUrl(avatarUrl);
        employeeAccountRepository.save(employeeAccount);
    }

    @Override
    public EmployeeDTO viewProfile(Integer employeeId) {
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElse(null);
        if (employeeAccount == null) {
            throw new RuntimeException("Không tìm thấy tài khoản nhân viên với ID: " + employeeId);
        }
        EmployeeEntity employee = employeeAccount.getEmployee();
        if (employee == null) {
            throw new RuntimeException("Không tìm thấy thông tin nhân viên cho tài khoản ID: " + employeeId);
        }
        return employeeConverter.convertToDTO(employee);
    }

    @Override
    public void updateInfo(Integer employeeId, EmployeeDTO employeeDTO) {
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản nhân viên với ID: " + employeeId));
        EmployeeEntity employee = employeeAccount.getEmployee();

        if (employee == null) {
            throw new RuntimeException("Không tìm thấy thông tin nhân viên cho tài khoản ID: " + employeeId);
        }

        if(employeeDTO.getName() != null && !employeeDTO.getName().trim().isEmpty()) {
            employee.setName(employeeDTO.getName());
        }

        if(employeeDTO.getEmail() != null && !employeeDTO.getEmail().trim().isEmpty()) {
            employee.setEmail(employeeDTO.getEmail());
        }

        if(employeeDTO.getPhoneNumber() != null && !employeeDTO.getPhoneNumber().trim().isEmpty()) {
            employee.setPhoneNumber(employeeDTO.getPhoneNumber());
        }

        if(employeeDTO.getAddress() != null && !employeeDTO.getAddress().trim().isEmpty()) {
            employee.setAddress(employeeDTO.getAddress());
        }

        if(employeeDTO.getBirthday() != null && !employeeDTO.getBirthday().trim().isEmpty()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate birthday = LocalDate.parse(employeeDTO.getBirthday(), formatter);
            employee.setBirthday(birthday);
        }

        if(employeeDTO.getGender() != null && !employeeDTO.getGender().trim().isEmpty()) {
            employee.setGender(employeeDTO.getGender());
        }

        employeeAccountRepository.save(employeeAccount);
    }

    @Override
    public void changePassword(Integer employeeId, Map<String, String> request) {
        EmployeeAccountEntity employeeAccount = employeeAccountRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản nhân viênvới ID: " + employeeId));

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không được để trống!");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu mới không được để trống!");
        }

        if (!passwordEncoder.matches(currentPassword, employeeAccount.getPassword())) {
            throw new RuntimeException("Mật khẩu hiện tại không đúng!");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        employeeAccount.setPassword(encodedNewPassword);
        employeeAccountRepository.save(employeeAccount);
    }
}
