package com.example.finance.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
