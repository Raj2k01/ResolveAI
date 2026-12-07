package com.resolveai.incident.service;

import com.resolveai.incident.entity.AppUser;
import com.resolveai.incident.entity.RefreshToken;
import com.resolveai.incident.exception.InvalidTokenException;
import com.resolveai.incident.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpirationDays;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${application.security.jwt.refresh-token-expiration-days}")
            long refreshTokenExpirationDays
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpirationDays =
                refreshTokenExpirationDays;
    }

    public String createRefreshToken(AppUser user) {
        String rawToken =
                UUID.randomUUID() + "." + UUID.randomUUID();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hash(rawToken));
        refreshToken.setExpiresAt(
                LocalDateTime.now()
                        .plusDays(refreshTokenExpirationDays)
        );
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    public AppUser validateAndRotate(String rawToken) {
        RefreshToken storedToken =
                refreshTokenRepository
                        .findByTokenHashAndRevokedFalse(
                                hash(rawToken)
                        )
                        .orElseThrow(() ->
                                new InvalidTokenException(
                                        "Refresh token is invalid"
                                )
                        );

        if (storedToken.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            storedToken.setRevoked(true);

            throw new InvalidTokenException(
                    "Refresh token has expired"
            );
        }

        storedToken.setRevoked(true);

        return storedToken.getUser();
    }

    private String hash(String value) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] result = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(result);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    exception
            );
        }
    }
}