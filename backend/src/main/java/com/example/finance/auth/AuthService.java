package com.example.finance.auth;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new EmailAlreadyUsedException();
        }
        User user = new User(request.email(), passwordEncoder.encode(request.password()));
        try {
            User saved = users.saveAndFlush(user);
            return new UserResponse(saved.getId(), saved.getEmail());
        } catch (DataIntegrityViolationException e) {
            // Another request registered the same email after our check
            throw new EmailAlreadyUsedException();
        }
    }
}
