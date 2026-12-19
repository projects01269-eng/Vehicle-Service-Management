package com.vsms.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<CustomUserDetails> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
            return Optional.of(details);
        }
        return Optional.empty();
    }

    public static Long getCurrentUserId() {
        return getCurrentUser().map(CustomUserDetails::getId).orElse(null);
    }

    public static String getCurrentUsername() {
        return getCurrentUser().map(CustomUserDetails::getUsername).orElse("system");
    }

    public static boolean hasRole(String roleName) {
        return getCurrentUser()
                .map(u -> u.getRoleName().equals(roleName))
                .orElse(false);
    }
}
