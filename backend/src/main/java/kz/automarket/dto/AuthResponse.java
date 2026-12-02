package kz.automarket.dto;
public record AuthResponse(String token, String tokenType, String userId, String name, String email) {}
