package co.com.auth.dto;

public record LoginRequest(
        String username,
        String password
) {}