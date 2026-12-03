package com.crm.gym.web.security;

import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class BasicAuthCredentialsExtractor {

    private static final String BASIC_PREFIX = "Basic ";

    public Credentials extract(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.regionMatches(true, 0, BASIC_PREFIX, 0, BASIC_PREFIX.length())) {
            throw new AuthenticationException("Basic authentication is required");
        }
        String decoded = decode(header.substring(BASIC_PREFIX.length()).trim());
        int separator = decoded.indexOf(':');
        if (separator <= 0) {
            throw new AuthenticationException("Malformed Basic authentication header");
        }
        return new Credentials(decoded.substring(0, separator), decoded.substring(separator + 1));
    }

    private static String decode(String token) {
        try {
            return new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException("Malformed Basic authentication header");
        }
    }
}
