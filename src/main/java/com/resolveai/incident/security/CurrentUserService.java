package com.resolveai.incident.security;

import com.resolveai.incident.entity.AppUser;
import com.resolveai.incident.enums.Role;
import com.resolveai.incident.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final AppUserRepository appUserRepository;

    public CurrentUserService(
            AppUserRepository appUserRepository
    ) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "Authenticated user is required"
            );
        }

        return appUserRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Authenticated user was not found"
                        )
                );
    }

    public boolean hasAnyRole(Role... roles) {
        AppUser currentUser = getCurrentUser();

        for (Role role : roles) {
            if (currentUser.getRoles().contains(role)) {
                return true;
            }
        }

        return false;
    }

    public boolean canViewAllIncidents() {
        return hasAnyRole(
                Role.ROLE_SUPPORT_ENGINEER,
                Role.ROLE_TEAM_LEAD,
                Role.ROLE_ADMIN
        );
    }
}