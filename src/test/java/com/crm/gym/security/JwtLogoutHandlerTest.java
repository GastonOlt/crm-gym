package com.crm.gym.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class JwtLogoutHandlerTest {

    private final TokenBlacklist tokenBlacklist = mock(TokenBlacklist.class);
    private final JwtLogoutHandler logoutHandler = new JwtLogoutHandler(tokenBlacklist);
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void logoutShouldRevokeTheTokenOfTheAuthenticatedUser() {
        Jwt jwt = Jwt.withTokenValue("value").header("alg", "HS256").jti("token-1").subject("John.Smith")
                .expiresAt(Instant.parse("2026-12-14T11:00:00Z")).build();

        logoutHandler.logout(request, response, new JwtAuthenticationToken(jwt));

        verify(tokenBlacklist).revoke(jwt);
    }

    @Test
    void logoutShouldIgnoreAuthenticationsWithoutJwt() {
        logoutHandler.logout(request, response, UsernamePasswordAuthenticationToken.unauthenticated("John", "x"));
        logoutHandler.logout(request, response, null);

        verifyNoInteractions(tokenBlacklist);
    }
}
