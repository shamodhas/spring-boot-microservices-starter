package lk.ijse.userservice.service;

import lk.ijse.userservice.dto.AuthRequest;
import lk.ijse.userservice.dto.AuthResponse;
import lk.ijse.userservice.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ========================================================
 * Author  : Shamodha Sahan
 * GitHub  : https://github.com/shamodhas
 * Website : https://shamodha.com
 * ========================================================
 * Date    : 12/10/2026 11:41 PM
 * Project : microservice
 * ========================================================
 */

@Service
public class AuthService {

    private record UserRecord(String encodedPassword, String role) {}

    private final Map<String, UserRecord> users = new ConcurrentHashMap<>();
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtService jwtService;

    public AuthService(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public AuthResponse register(AuthRequest request) {
        if (users.containsKey(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        String role = (request.role() == null || request.role().isBlank()) ? "USER" : request.role().toUpperCase();
        users.put(request.username(), new UserRecord(passwordEncoder.encode(request.password()), role));
        String token = jwtService.generateToken(request.username(), role);
        return new AuthResponse(token, request.username(), role);
    }

    public AuthResponse login(AuthRequest request) {
        UserRecord record = users.get(request.username());
        if (record == null || !passwordEncoder.matches(request.password(), record.encodedPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtService.generateToken(request.username(), record.role());
        return new AuthResponse(token, request.username(), record.role());
    }
}