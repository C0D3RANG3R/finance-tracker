package com.example.finance.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// In memory: resets on restart and is not shared between application instances
@Component
public class LoginAttemptLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private record Attempts(int count, Instant windowEnds) {
    }

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public void recordAttempt(String email) {
        Instant now = clock.instant();
        // Stops made-up emails from filling memory with old entries
        if (attempts.size() > 10_000) {
            attempts.values().removeIf(a -> !a.windowEnds().isAfter(now));
        }
        // compute is atomic for each key
        Attempts current = attempts.compute(email, (key, old) ->
                old == null || !old.windowEnds().isAfter(now)
                        ? new Attempts(1, now.plus(WINDOW))
                        : new Attempts(old.count() + 1, old.windowEnds()));
        if (current.count() > MAX_ATTEMPTS) {
            throw new TooManyAttemptsException(Duration.between(now, current.windowEnds()));
        }
    }

    public void reset(String email) {
        attempts.remove(email);
    }
}
