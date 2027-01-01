package com.example.finance.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {

    private final RefreshTokenRepository refreshTokens;
    private final TokenService accessTokens;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();

    public SessionService(RefreshTokenRepository refreshTokens, TokenService accessTokens,
                          @Value("${app.auth.refresh-token-ttl}") Duration ttl) {
        this.refreshTokens = refreshTokens;
        this.accessTokens = accessTokens;
        this.ttl = ttl;
    }

    @Transactional
    public Session start(Long userId) {
        return create(userId);
    }

    // noRollbackFor: revoking all tokens must be saved even though we then throw
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Session rotate(String rawToken) {
        RefreshToken token = refreshTokens.findByTokenHash(hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = Instant.now();
        if (token.getExpiresAt().isBefore(now)) {
            throw new InvalidRefreshTokenException();
        }
        if (refreshTokens.revoke(token.getId(), now) == 0) {
            // A used token came back: assume theft and end every session
            refreshTokens.revokeAllForUser(token.getUserId(), now);
            throw new InvalidRefreshTokenException();
        }
        return create(token.getUserId());
    }

    @Transactional
    public void end(String rawToken) {
        refreshTokens.findByTokenHash(hash(rawToken))
                .ifPresent(token -> refreshTokens.revoke(token.getId(), Instant.now()));
    }

    private Session create(Long userId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(userId, hash(raw), Instant.now().plus(ttl)));
        return new Session(accessTokens.issue(userId), raw);
    }

    private static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
