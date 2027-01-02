package com.example.finance.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {

    @Test
    void blocksTheSixthAttemptUntilTheWindowEnds() {
        Clock clock = mock(Clock.class);
        Instant start = Instant.parse("2027-01-02T10:00:00Z");
        when(clock.instant()).thenReturn(start);
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock);

        for (int i = 0; i < 5; i++) {
            limiter.recordAttempt("asha@example.com");
        }
        assertThatThrownBy(() -> limiter.recordAttempt("asha@example.com"))
                .isInstanceOf(TooManyAttemptsException.class);
        assertThatCode(() -> limiter.recordAttempt("ravi@example.com")).doesNotThrowAnyException();

        when(clock.instant()).thenReturn(start.plusSeconds(15 * 60));
        assertThatCode(() -> limiter.recordAttempt("asha@example.com")).doesNotThrowAnyException();
    }
}
