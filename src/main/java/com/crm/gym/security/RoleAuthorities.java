package com.crm.gym.security;

import com.crm.gym.model.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

public final class RoleAuthorities {

    public static final String PREFIX = "ROLE_";

    private RoleAuthorities() {
    }

    public static UserRole roleOf(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority != null && authority.startsWith(PREFIX))
                .map(authority -> UserRole.valueOf(authority.substring(PREFIX.length())))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Authenticated user without role"));
    }
}
