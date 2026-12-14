package com.crm.gym.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginAttemptServiceTest {

    private static final String USERNAME = "John.Smith";
    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private final Clock clock = mock(Clock.class);
    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        at(NOW);
        loginAttemptService = new LoginAttemptService(SecurityTestData.properties(), clock);
    }

    @Test
    void userShouldNotBeBlockedBeforeTheThirdFailedLogin() {
        failLogins(2);

        assertFalse(loginAttemptService.isBlocked(USERNAME));
    }

    @Test
    void userShouldBeBlockedForFiveMinutesAfterThreeFailedLogins() {
        failLogins(3);

        assertTrue(loginAttemptService.isBlocked(USERNAME));
        at(NOW.plus(Duration.ofMinutes(5)).minusSeconds(1));
        assertTrue(loginAttemptService.isBlocked(USERNAME));
        at(NOW.plus(Duration.ofMinutes(5)));
        assertFalse(loginAttemptService.isBlocked(USERNAME));
    }

    @Test
    void failedLoginAfterTheBlockExpiresShouldStartCountingAgain() {
        failLogins(3);
        at(NOW.plus(Duration.ofMinutes(6)));

        failLogins(2);

        assertFalse(loginAttemptService.isBlocked(USERNAME));
    }

    @Test
    void successfulLoginShouldResetTheFailedAttempts() {
        failLogins(2);

        loginAttemptService.loginSucceeded(USERNAME);
        failLogins(1);

        assertFalse(loginAttemptService.isBlocked(USERNAME));
    }

    @Test
    void failedLoginsShouldOnlyBlockTheirOwnUser() {
        failLogins(3);

        assertFalse(loginAttemptService.isBlocked("Jane.Doe"));
    }

    private void failLogins(int times) {
        for (int i = 0; i < times; i++) {
            loginAttemptService.loginFailed(USERNAME);
        }
    }

    private void at(Instant instant) {
        when(clock.instant()).thenReturn(instant);
    }
}
