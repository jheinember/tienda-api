package co.com.auth.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}