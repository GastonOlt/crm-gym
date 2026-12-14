package com.crm.gym.security;

import java.time.Duration;
import java.util.List;

public final class SecurityTestData {

    public static final String SECRET = "test-secret-with-at-least-thirty-two-bytes";
    public static final Duration EXPIRATION = Duration.ofHours(1);

    private SecurityTestData() {
    }

    public static SecurityProperties properties() {
        return new SecurityProperties(new SecurityProperties.Jwt(SECRET, EXPIRATION),
                new SecurityProperties.LoginAttempts(3, Duration.ofMinutes(5)),
                new SecurityProperties.Cors(List.of("http://localhost:3000")));
    }
}
