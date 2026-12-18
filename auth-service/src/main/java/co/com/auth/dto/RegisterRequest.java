package co.com.auth.dto;

public record RegisterRequest(
        String username,
        String email,
        String password
) {}