package com.example.finance.auth;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LoginController {

    private final LoginService loginService;
    private final UserRepository users;

    public LoginController(LoginService loginService, UserRepository users) {
        this.loginService = loginService;
        this.users = users;
    }

    @PostMapping("/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        // The user id comes from the verified token, never from the request
        return users.findById(Long.valueOf(jwt.getSubject()))
                .map(user -> new UserResponse(user.getId(), user.getEmail()))
                .orElseThrow(InvalidCredentialsException::new);
    }
}
