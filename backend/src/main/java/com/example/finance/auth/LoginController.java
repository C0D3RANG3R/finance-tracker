package com.example.finance.auth;

import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LoginController {

    private static final String COOKIE = "refresh_token";

    private final LoginService loginService;
    private final SessionService sessions;
    private final UserRepository users;
    private final Duration ttl;
    private final boolean secure;

    public LoginController(LoginService loginService, SessionService sessions, UserRepository users,
                           @Value("${app.auth.refresh-token-ttl}") Duration ttl,
                           @Value("${app.auth.cookie-secure}") boolean secure) {
        this.loginService = loginService;
        this.sessions = sessions;
        this.users = users;
        this.ttl = ttl;
        this.secure = secure;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return respond(sessions.start(loginService.authenticate(request)));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(name = COOKIE, required = false) String token) {
        if (token == null) {
            throw new InvalidRefreshTokenException();
        }
        return respond(sessions.rotate(token));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String token) {
        if (token != null) {
            sessions.end(token);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO))
                .build();
    }

    private ResponseEntity<TokenResponse> respond(Session session) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(session.refreshToken(), ttl))
                .body(session.access());
    }

    private String cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(maxAge)
                .build()
                .toString();
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        // The user id comes from the verified token, never from the request
        return users.findById(Long.valueOf(jwt.getSubject()))
                .map(user -> new UserResponse(user.getId(), user.getEmail()))
                .orElseThrow(InvalidCredentialsException::new);
    }
}
