package com.crm.gym.workload.client;

import com.crm.gym.workload.WorkloadProperties;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceTokenProviderTest {

    private static final String SECRET = "a-test-secret-with-at-least-thirty-two-bytes";
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    private final ServiceTokenProvider provider = new ServiceTokenProvider(
            new WorkloadProperties(new WorkloadProperties.Jwt(SECRET, "gym-crm", "trainer-workload-service",
                    Duration.ofMinutes(5)), null),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void tokenShouldIdentifyThisServiceForTheWorkloadServiceWithWriteScope() {
        Jwt jwt = decoder(SECRET).decode(provider.issueToken());

        assertEquals("gym-crm", jwt.getClaimAsString("iss"));
        assertEquals("gym-crm", jwt.getSubject());
        assertEquals(List.of("trainer-workload-service"), jwt.getAudience());
        assertEquals("workload:write", jwt.getClaimAsString("scope"));
        assertEquals(NOW.plus(Duration.ofMinutes(5)), jwt.getExpiresAt());
    }

    @Test
    void everyTokenShouldHaveItsOwnId() {
        assertNotEquals(decoder(SECRET).decode(provider.issueToken()).getId(),
                decoder(SECRET).decode(provider.issueToken()).getId());
    }

    @Test
    void tokenShouldNotBeAcceptedWithAnotherKey() {
        String token = provider.issueToken();

        assertThrows(JwtException.class, () -> decoder("another-secret-with-at-least-thirty-two-bytes")
                .decode(token));
    }

    @Test
    void shortSecretShouldBeRejected() {
        assertThrows(IllegalStateException.class,
                () -> new WorkloadProperties.Jwt("short", "gym-crm", "trainer-workload-service", Duration.ofMinutes(5)));
    }

    private static NimbusJwtDecoder decoder(String secret) {
        return NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
