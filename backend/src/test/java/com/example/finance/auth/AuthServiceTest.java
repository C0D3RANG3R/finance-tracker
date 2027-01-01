package com.example.finance.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks AuthService authService;

    private final RegisterRequest request =
            new RegisterRequest("asha@example.com", "made-up-password");

    @Test
    void savesTheHashNotThePassword() {
        when(passwordEncoder.encode("made-up-password")).thenReturn("hashed");
        when(users.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        authService.register(request);

        verify(users).saveAndFlush(argThat(user -> user.getPasswordHash().equals("hashed")));
    }

    @Test
    void rejectsAnExistingEmail() {
        when(users.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyUsedException.class);
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void handlesTwoRequestsRacingForOneEmail() {
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(users.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }
}
