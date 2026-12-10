package lk.ijse.userservice.dto;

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

public record AuthResponse(String token, String username, String role) {}
