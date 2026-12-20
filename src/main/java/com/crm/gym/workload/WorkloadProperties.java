package com.crm.gym.workload;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties("gym.workload")
public record WorkloadProperties(Jwt jwt, CircuitBreaker circuitBreaker) {

    public record Jwt(String secret, String issuer, String audience, Duration expiration) {

        static final int MIN_SECRET_BYTES = 32;

        public Jwt {
            if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
                throw new IllegalStateException(
                        "gym.workload.jwt.secret must have at least " + MIN_SECRET_BYTES + " bytes for HS256");
            }
        }
    }

    public record CircuitBreaker(int slidingWindowSize, int minimumNumberOfCalls, float failureRateThreshold,
                                 Duration waitDurationInOpenState, int permittedCallsInHalfOpenState) {
    }
}
