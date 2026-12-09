package com.collabnotes.service;

import com.collabnotes.entity.RefreshToken;
import com.collabnotes.entity.User;
import com.collabnotes.exception.UnauthorizedException;
import com.collabnotes.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long lifetimeSeconds;

    public RefreshTokenService(RefreshTokenRepository repository,
                               @Value("${app.auth.refresh-token-expiration}") long lifetimeSeconds) {
        this.repository = repository;
        this.lifetimeSeconds = lifetimeSeconds;
    }

    @Transactional
    public IssuedRefreshToken issue(User user) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshToken(user, hash(rawToken), Instant.now().plusSeconds(lifetimeSeconds)));
        return new IssuedRefreshToken(rawToken, Instant.now().plusSeconds(lifetimeSeconds));
    }

    @Transactional
    public RotationResult rotate(String rawToken) {
        RefreshToken oldToken = findUsable(rawToken);
        oldToken.revoke();
        IssuedRefreshToken replacement = issue(oldToken.getUser());
        return new RotationResult(oldToken.getUser(), replacement);
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        repository.findByTokenHash(hash(rawToken)).ifPresent(RefreshToken::revoke);
    }

    private RefreshToken findUsable(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        RefreshToken token = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (token.getRevokedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        return token;
    }

    private String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public record IssuedRefreshToken(String rawToken, Instant expiresAt) {}
    public record RotationResult(User user, IssuedRefreshToken replacement) {}
}
