package com.management.employee.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.management.employee.Entity.EmployeeAccountEntity;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecutityConfig {
    private final EmployeeAccountEntity employeeAccountEntity;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> employeeAccountEntity;
    }
}
