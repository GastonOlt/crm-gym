package com.crm.gym.service.impl;

import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.UserBlockedException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.security.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

import static com.crm.gym.support.TestEntities.credentials;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    private static final String USERNAME = "John.Smith";
    private static final Credentials CREDENTIALS = credentials(USERNAME);
    private static final String TOKEN = "signed.jwt.token";

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private LoginAttemptService loginAttemptService;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private GymMetrics gymMetrics;

    private AuthenticationServiceImpl authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationServiceImpl();
        authenticationService.setAuthenticationManager(authenticationManager);
        authenticationService.setLoginAttemptService(loginAttemptService);
        authenticationService.setJwtTokenService(jwtTokenService);
        authenticationService.setGymMetrics(gymMetrics);
    }

    @Test
    void loginShouldReturnTokenWithTheRoleOfTheUserWhenCredentialsAreValid() {
        givenAuthenticatedAs("ROLE_TRAINER");
        when(jwtTokenService.issue(USERNAME, UserRole.TRAINER)).thenReturn(TOKEN);

        assertEquals(TOKEN, authenticationService.login(CREDENTIALS));

        verify(loginAttemptService).loginSucceeded(USERNAME);
        verify(gymMetrics).authenticationSucceeded();
    }

    @Test
    void loginShouldRegisterFailedAttemptWhenCredentialsAreInvalid() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        AuthenticationException exception =
                assertThrows(AuthenticationException.class, () -> authenticationService.login(CREDENTIALS));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(loginAttemptService).loginFailed(USERNAME);
        verify(gymMetrics).authenticationFailed();
        verifyNoInteractions(jwtTokenService);
    }

    @Test
    void loginShouldRejectBlockedUserWithoutCheckingTheCredentials() {
        when(loginAttemptService.isBlocked(USERNAME)).thenReturn(true);

        assertThrows(UserBlockedException.class, () -> authenticationService.login(CREDENTIALS));

        verifyNoInteractions(authenticationManager, jwtTokenService);
        verify(loginAttemptService, never()).loginFailed(USERNAME);
        verify(gymMetrics).authenticationFailed();
    }

    @Test
    void loginShouldRejectMissingCredentials() {
        assertThrows(IllegalArgumentException.class, () -> authenticationService.login(null));
        verifyNoInteractions(authenticationManager);
    }

    private void givenAuthenticatedAs(String authority) {
        when(authenticationManager.authenticate(any())).thenReturn(UsernamePasswordAuthenticationToken
                .authenticated(USERNAME, null, AuthorityUtils.createAuthorityList(authority)));
    }
}
