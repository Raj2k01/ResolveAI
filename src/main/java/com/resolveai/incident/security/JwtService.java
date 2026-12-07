package com.resolveai.incident.security;

import com.resolveai.incident.entity.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long accessTokenExpirationSeconds;
    private final String issuer;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${application.security.jwt.access-token-expiration-seconds}")
            long accessTokenExpirationSeconds,
            @Value("${application.security.jwt.issuer}")
            String issuer
    ) {
        this.jwtEncoder = jwtEncoder;
        this.accessTokenExpirationSeconds =
                accessTokenExpirationSeconds;
        this.issuer = issuer;
    }

    public String generateAccessToken(AppUser user) {
        Instant now = Instant.now();

        List<String> roles = user.getRoles()
                .stream()
                .map(Enum::name)
                .sorted()
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(
                        now.plusSeconds(
                                accessTokenExpirationSeconds
                        )
                )
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("fullName", user.getFullName())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }
}