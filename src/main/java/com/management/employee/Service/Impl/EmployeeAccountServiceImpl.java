package com.management.employee.Service.Impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Repository.EmployeeAccountRepository;
import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.Utils.JwtTokenUtil;

@Service
public class EmployeeAccountServiceImpl implements EmployeeAccountService {
    @Autowired
    private EmployeeAccountRepository employeeAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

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

}
