package com.example.finance.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SessionServiceTest {

    private final RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
    private final TokenService accessTokens = mock(TokenService.class);
    private final SessionService sessions =
            new SessionService(repository, accessTokens, Duration.ofDays(7));

    @Test
    void reusingATokenEndsEverySession() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(
                new RefreshToken(7L, "hash", Instant.now().plusSeconds(60))));
        when(repository.revoke(any(), any())).thenReturn(0);

        assertThatThrownBy(() -> sessions.rotate("used-token"))
                .isInstanceOf(InvalidRefreshTokenException.class);
        verify(repository).revokeAllForUser(eq(7L), any());
        verifyNoInteractions(accessTokens);
    }

    @Test
    void rejectsAnExpiredToken() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(
                new RefreshToken(7L, "hash", Instant.now().minusSeconds(60))));

        assertThatThrownBy(() -> sessions.rotate("old-token"))
                .isInstanceOf(InvalidRefreshTokenException.class);
        verifyNoInteractions(accessTokens);
    }
}
