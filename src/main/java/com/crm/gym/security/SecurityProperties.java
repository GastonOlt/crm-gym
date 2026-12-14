package com.crm.gym.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@ConfigurationProperties("gym.security")
public record SecurityProperties(Jwt jwt, LoginAttempts loginAttempts, Cors cors) {

    public record Jwt(String secret, Duration expiration) {

        static final int MIN_SECRET_BYTES = 32;

        public Jwt {
            if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
                throw new IllegalStateException(
                        "gym.security.jwt.secret must have at least " + MIN_SECRET_BYTES + " bytes for HS256");
            }
        }
    }

    public record LoginAttempts(int maxAttempts, Duration blockDuration) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
