package com.crm.gym.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final Logger log = LoggerFactory.getLogger(LoginAttemptService.class);

    private final Map<String, Attempts> attemptsByUsername = new ConcurrentHashMap<>();
    private final int maxAttempts;
    private final Duration blockDuration;
    private final Clock clock;

    public LoginAttemptService(SecurityProperties properties, Clock clock) {
        this.maxAttempts = properties.loginAttempts().maxAttempts();
        this.blockDuration = properties.loginAttempts().blockDuration();
        this.clock = clock;
    }

    public boolean isBlocked(String username) {
        Attempts attempts = attemptsByUsername.get(username);
        return attempts != null && attempts.isBlockedAt(clock.instant());
    }

    public void loginFailed(String username) {
        Instant now = clock.instant();
        Attempts attempts = attemptsByUsername.compute(username, (key, current) -> next(current, now));
        if (attempts.isBlockedAt(now)) {
            log.warn("User blocked after {} failed logins until {}: username={}", attempts.failures(),
                    attempts.blockedUntil(), username);
        } else {
            log.debug("Failed login {} of {}: username={}", attempts.failures(), maxAttempts, username);
        }
    }

    public void loginSucceeded(String username) {
        attemptsByUsername.remove(username);
    }

    private Attempts next(Attempts current, Instant now) {
        boolean expiredBlock = current != null && current.blockedUntil() != null && !current.isBlockedAt(now);
        int failures = current == null || expiredBlock ? 1 : current.failures() + 1;
        Instant blockedUntil = failures >= maxAttempts ? now.plus(blockDuration) : null;
        return new Attempts(failures, blockedUntil);
    }

    private record Attempts(int failures, Instant blockedUntil) {

        boolean isBlockedAt(Instant instant) {
            return blockedUntil != null && instant.isBefore(blockedUntil);
        }
    }
}
