package com.resolveai.incident.service;

import com.resolveai.incident.dto.auth.*;
import com.resolveai.incident.entity.AppUser;
import com.resolveai.incident.enums.Role;
import com.resolveai.incident.repository.AppUserRepository;
import com.resolveai.incident.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail =
                request.email().trim().toLowerCase();

        if (appUserRepository
                .existsByEmailIgnoreCase(normalizedEmail)) {

            throw new IllegalArgumentException(
                    "An account already exists for this email"
            );
        }

        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        user.setRoles(Set.of(Role.ROLE_EMPLOYEE));
        user.setEnabled(true);

        AppUser savedUser = appUserRepository.save(user);

        return createAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail =
                request.email().trim().toLowerCase();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                normalizedEmail,
                                request.password()
                        )
                );

        AppUser user = appUserRepository
                .findByEmailIgnoreCase(
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password"
                        )
                );

        return createAuthResponse(user);
    }

    public AuthResponse refresh(
            RefreshTokenRequest request
    ) {
        AppUser user =
                refreshTokenService.validateAndRotate(
                        request.refreshToken()
                );

        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(AppUser user) {
        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                refreshTokenService
                        .createRefreshToken(user);

        Set<String> roles = user.getRoles()
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet());

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService
                        .getAccessTokenExpirationSeconds(),
                refreshToken,
                user.getEmail(),
                user.getFullName(),
                roles
        );
    }
}