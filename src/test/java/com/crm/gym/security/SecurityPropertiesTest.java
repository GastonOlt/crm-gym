package com.crm.gym.security;

import com.crm.gym.model.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityPropertiesTest {

    @Test
    void jwtSecretShouldBeLongEnoughForHs256() {
        assertThrows(IllegalStateException.class, () -> new SecurityProperties.Jwt("short", Duration.ofHours(1)));
        assertThrows(IllegalStateException.class, () -> new SecurityProperties.Jwt(null, Duration.ofHours(1)));
    }

    @Test
    void roleShouldBeReadFromTheRoleAuthority() {
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                "John.Smith", null, AuthorityUtils.createAuthorityList("OTHER", "ROLE_TRAINEE"));

        assertEquals(UserRole.TRAINEE, RoleAuthorities.roleOf(authentication));
    }

    @Test
    void authenticationWithoutRoleShouldBeRejected() {
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                "John.Smith", null, AuthorityUtils.NO_AUTHORITIES);

        assertThrows(IllegalStateException.class, () -> RoleAuthorities.roleOf(authentication));
    }
}
