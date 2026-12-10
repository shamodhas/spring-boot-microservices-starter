package lk.ijse.userservice.dto;

/**
 * ========================================================
 * Author  : Shamodha Sahan
 * GitHub  : https://github.com/shamodhas
 * Website : https://shamodha.com
 * ========================================================
 * Date    : 12/10/2026 11:40 PM
 * Project : microservice
 * ========================================================
 */

public record AuthRequest(String username, String password, String role) {}