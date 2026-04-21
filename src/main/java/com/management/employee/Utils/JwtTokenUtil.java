package com.management.employee.Utils;

import org.springframework.stereotype.Component;
import com.management.employee.Entity.EmployeeAccountEntity;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.security.Key;
import java.util.*;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtTokenUtil {

    @Value("${jwt.secretKey}")
    private String secretKey;

    // ================== GENERATE TOKEN ==================
    public String generateToken(EmployeeAccountEntity employeeAccount) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", employeeAccount.getUsername());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(employeeAccount.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                // ❌ Không set expiration → token vô hạn
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ================== KEY ==================
    private Key getSigningKey() {
        byte[] bytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(bytes);
    }

    // ================== EXTRACT CLAIM ==================
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // ================== CHECK EXPIRED ==================
    public boolean isTokenExpired(String token) {
        try {
            Date expirationDate = extractClaim(token, Claims::getExpiration);
            if (expirationDate == null)
                return false; // token vô hạn
            return expirationDate.before(new Date());
        } catch (Exception e) {
            return true; // nếu lỗi parse → coi như expired
        }
    }

    // ================== PARSE TOKEN ==================
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            throw new RuntimeException("Invalid or malformed token");
        }
    }

    // ================== GET USERNAME ==================
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // ================== VALIDATE ==================
    public boolean validateToken(String token, EmployeeAccountEntity employeeAccount) {
        try {
            final String username = extractUsername(token);
            return (username.equals(employeeAccount.getUsername()) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }
}