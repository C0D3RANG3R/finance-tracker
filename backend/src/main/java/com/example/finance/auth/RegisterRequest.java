package com.example.finance.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 12, max = 72) String password) {

    // Normalise before validation, so " Asha@Example.com " and "asha@example.com" match
    public RegisterRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    // BCrypt's limit is 72 bytes, and some characters take more than one byte
    @AssertTrue(message = "password is too long")
    public boolean isPasswordWithinByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Keeps the password out of logs
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + "]";
    }
}
