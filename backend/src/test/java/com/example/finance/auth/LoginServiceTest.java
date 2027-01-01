package com.example.finance.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class LoginServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final TokenService tokens = mock(TokenService.class);
    private final LoginRequest request = new LoginRequest("asha@example.com", "wrong-password");

    @Test
    void rejectsAWrongPassword() {
        when(users.findByEmail("asha@example.com"))
                .thenReturn(Optional.of(new User("asha@example.com", "hash")));

        assertThatThrownBy(() -> new LoginService(users, encoder, tokens).login(request))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(tokens);
    }

    @Test
    void stillChecksAHashForAnUnknownEmail() {
        when(encoder.encode(any())).thenReturn("dummy-hash");
        when(users.findByEmail("asha@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new LoginService(users, encoder, tokens).login(request))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(encoder).matches("wrong-password", "dummy-hash");
    }
}
