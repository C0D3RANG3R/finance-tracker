package com.example.finance.auth;

import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String dummyHash;
    private final LoginAttemptLimiter limiter;

    public LoginService(UserRepository users, PasswordEncoder passwordEncoder,
                        LoginAttemptLimiter limiter) {
        this.limiter = limiter;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    public Long authenticate(LoginRequest request) {
        // Counted before the password check, so parallel guesses can't slip through
        limiter.recordAttempt(request.email());
        Optional<User> user = users.findByEmail(request.email());
        // Always run BCrypt, so response time doesn't reveal whether the email exists
        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user.isEmpty() || !matches) {
            throw new InvalidCredentialsException();
        }
        limiter.reset(request.email());
        return user.get().getId();
    }
}
