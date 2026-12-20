package com.crm.gym.workload.client;

import com.crm.gym.workload.WorkloadProperties;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class ServiceTokenProvider {

    public static final String SCOPE_CLAIM = "scope";
    public static final String WRITE_SCOPE = "workload:write";

    private static final JwsHeader HEADER = JwsHeader.with(MacAlgorithm.HS256).build();
    private static final String HMAC_SHA_256 = "HmacSHA256";

    private final WorkloadProperties.Jwt settings;
    private final JwtEncoder encoder;
    private final Clock clock;

    public ServiceTokenProvider(WorkloadProperties properties, Clock clock) {
        this.settings = properties.jwt();
        this.encoder = NimbusJwtEncoder
                .withSecretKey(new SecretKeySpec(settings.secret().getBytes(StandardCharsets.UTF_8), HMAC_SHA_256))
                .algorithm(MacAlgorithm.HS256)
                .build();
        this.clock = clock;
    }

    public String issueToken() {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .issuer(settings.issuer())
                .subject(settings.issuer())
                .audience(List.of(settings.audience()))
                .issuedAt(now)
                .expiresAt(now.plus(settings.expiration()))
                .claim(SCOPE_CLAIM, WRITE_SCOPE)
                .build();
        return encoder.encode(JwtEncoderParameters.from(HEADER, claims)).getTokenValue();
    }
}
