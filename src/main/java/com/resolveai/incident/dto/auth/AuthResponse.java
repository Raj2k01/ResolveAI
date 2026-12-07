package com.resolveai.incident.dto.auth;

import java.util.Set;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessTokenExpiresInSeconds,
        String refreshToken,
        String email,
        String fullName,
        Set<String> roles
) {
}