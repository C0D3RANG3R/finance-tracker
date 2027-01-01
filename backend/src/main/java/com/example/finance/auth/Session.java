package com.example.finance.auth;

public record Session(TokenResponse access, String refreshToken) {
}
