package com.crm.gym.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenBlacklistTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private final TokenBlacklist tokenBlacklist = new TokenBlacklist(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void tokenShouldBeValidUntilItIsRevoked() {
        Jwt jwt = jwt("token-1", NOW.plus(Duration.ofHours(1)));

        assertFalse(tokenBlacklist.validate(jwt).hasErrors());

        tokenBlacklist.revoke(jwt);

        assertTrue(tokenBlacklist.isRevoked(jwt));
        assertEquals("The token has been revoked",
                tokenBlacklist.validate(jwt).getErrors().iterator().next().getDescription());
    }

    @Test
    void revokingATokenShouldNotAffectOtherTokens() {
        tokenBlacklist.revoke(jwt("token-1", NOW.plus(Duration.ofHours(1))));

        assertFalse(tokenBlacklist.isRevoked(jwt("token-2", NOW.plus(Duration.ofHours(1)))));
    }

    @Test
    void expiredTokensShouldBeRemovedWhenAnotherTokenIsRevoked() {
        Jwt expired = jwt("expired", NOW.minusSeconds(1));
        tokenBlacklist.revoke(expired);

        tokenBlacklist.revoke(jwt("token-1", NOW.plus(Duration.ofHours(1))));

        assertFalse(tokenBlacklist.isRevoked(expired));
    }

    @Test
    void tokenWithoutIdShouldNeverBeConsideredRevoked() {
        Jwt withoutId = Jwt.withTokenValue("value").header("alg", "HS256").subject("John.Smith").build();

        assertFalse(tokenBlacklist.isRevoked(withoutId));
    }

    private static Jwt jwt(String id, Instant expiresAt) {
        return Jwt.withTokenValue("value-" + id).header("alg", "HS256").jti(id).subject("John.Smith")
                .issuedAt(expiresAt.minus(Duration.ofHours(1))).expiresAt(expiresAt).build();
    }
}
