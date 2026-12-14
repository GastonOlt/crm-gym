package com.crm.gym.security;

import com.crm.gym.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class JwtTokenService {

    public static final String ROLE_CLAIM = "role";

    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);
    private static final JwsHeader HEADER = JwsHeader.with(MacAlgorithm.HS256).build();

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;
    private final Clock clock;

    public JwtTokenService(JwtEncoder jwtEncoder, SecurityProperties properties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.expiration = properties.jwt().expiration();
        this.clock = clock;
    }

    public String issue(String username, UserRole role) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .claim(ROLE_CLAIM, role.name())
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(HEADER, claims)).getTokenValue();
        log.debug("JWT issued: username={}, role={}, expiresAt={}", username, role, claims.getExpiresAt());
        return token;
    }
}
