package com.example.cms.auth.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn, UserDto user) {
}
