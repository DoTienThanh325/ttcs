package com.management.employee.Filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import org.springframework.data.util.Pair;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.management.employee.Entity.EmployeeAccountEntity;
import com.management.employee.Utils.JwtTokenUtil;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (isBypassToken(request)) {
                filterChain.doFilter(request, response);
                return;
            }

            final String authHeader = request.getHeader("Authorization");
            System.out.println("1. Header lấy được từ Postman: " + authHeader); // DEBUG

            String token = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            } else if (request.getServletPath().startsWith("/ws") && request.getParameter("token") != null) {
                token = request.getParameter("token");
                System.out.println("1. Token lấy từ URL parameter (WebSocket): " + token);
            }

            if (token == null) {
                System.out.println("-> BỊ CHẶN: Header trống hoặc không có chữ Bearer"); // DEBUG
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                return;
            }
            final String username = jwtTokenUtil.extractUsername(token);
            System.out.println("2. Username giải mã được: " + username); // DEBUG

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                EmployeeAccountEntity employeeAccount = (EmployeeAccountEntity) userDetailsService
                        .loadUserByUsername(username);

                if (jwtTokenUtil.validateToken(token, employeeAccount)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            employeeAccount, null, employeeAccount.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.out.println("3. GÁN QUYỀN THÀNH CÔNG: " + employeeAccount.getAuthorities()); // DEBUG
                } else {
                    System.out.println("-> BỊ CHẶN: Validate token thất bại (Sai user hoặc token hết hạn)"); // DEBUG
                }
            }
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            System.out.println("!!! LỖI NGOẠI LỆ KHI ĐỌC TOKEN !!!");
            e.printStackTrace(); // Bắt buộc phải có dòng này để xem lỗi báo đỏ là gì
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
        }
    }

    private boolean isBypassToken(@NonNull HttpServletRequest request) {
        if (request.getMethod().equalsIgnoreCase("OPTIONS")) {
            return true; // Cho phép đi qua tất cả các CORS Preflight Requests
        }
        final List<Pair<String, String>> bypassTokens = Arrays.asList(
                Pair.of("/home", "GET"),
                Pair.of("/employee-accounts/login", "POST"),
                Pair.of("/uploads", "GET"));
        for (Pair<String, String> bypassToken : bypassTokens) {
            if (request.getServletPath().contains(bypassToken.getFirst())
                    && request.getMethod().equals(bypassToken.getSecond())) {
                return true;
            }
        }
        return false;
    }
}
