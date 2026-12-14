package com.crm.gym.security;

import com.crm.gym.model.UserRole;
import com.crm.gym.web.config.JwtConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenServiceTest {

    private final JwtConfig jwtConfig = new JwtConfig();
    private final SecurityProperties properties = SecurityTestData.properties();
    private final Clock clock = Clock.systemUTC();
    private final TokenBlacklist tokenBlacklist = new TokenBlacklist(clock);
    private final JwtDecoder decoder = jwtConfig.jwtDecoder(properties, tokenBlacklist);
    private final JwtTokenService tokenService =
            new JwtTokenService(jwtConfig.jwtEncoder(properties), properties, clock);

    @Test
    void issuedTokenShouldContainUsernameRoleIdAndExpiration() {
        Jwt jwt = decoder.decode(tokenService.issue("John.Smith", UserRole.TRAINEE));

        assertEquals("John.Smith", jwt.getSubject());
        assertEquals("TRAINEE", jwt.getClaimAsString(JwtTokenService.ROLE_CLAIM));
        assertNotNull(jwt.getId());
        assertEquals(Duration.ofHours(1), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
    }

    @Test
    void everyTokenShouldHaveItsOwnId() {
        Jwt first = decoder.decode(tokenService.issue("John.Smith", UserRole.TRAINEE));
        Jwt second = decoder.decode(tokenService.issue("John.Smith", UserRole.TRAINEE));

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void roleClaimShouldBecomeTheAuthorityOfTheAuthenticatedUser() {
        Jwt jwt = decoder.decode(tokenService.issue("Maria.Lopez", UserRole.TRAINER));

        JwtAuthenticationToken authentication =
                (JwtAuthenticationToken) jwtConfig.jwtAuthenticationConverter().convert(jwt);

        assertEquals(UserRole.TRAINER, RoleAuthorities.roleOf(authentication));
        assertEquals("Maria.Lopez", authentication.getName());
    }

    @Test
    void decoderShouldRejectRevokedTokens() {
        String token = tokenService.issue("John.Smith", UserRole.TRAINEE);
        tokenBlacklist.revoke(decoder.decode(token));

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void decoderShouldRejectExpiredTokens() {
        Clock past = Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC);
        String token = new JwtTokenService(jwtConfig.jwtEncoder(properties), properties, past)
                .issue("John.Smith", UserRole.TRAINEE);

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void decoderShouldRejectTokensSignedWithAnotherSecret() {
        SecurityProperties other = new SecurityProperties(
                new SecurityProperties.Jwt("another-secret-with-at-least-thirty-two-bytes", Duration.ofHours(1)),
                properties.loginAttempts(), properties.cors());
        String token = new JwtTokenService(jwtConfig.jwtEncoder(other), other, clock)
                .issue("John.Smith", UserRole.TRAINEE);

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }
}
