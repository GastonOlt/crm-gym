package com.crm.gym.web.security;

import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BasicAuthCredentialsExtractorTest {

    private final BasicAuthCredentialsExtractor extractor = new BasicAuthCredentialsExtractor();

    @Test
    void extractShouldDecodeUsernameAndPassword() {
        MockHttpServletRequest request = requestWith("Basic " + encode("John.Smith:pa:ss"));

        assertEquals(new Credentials("John.Smith", "pa:ss"), extractor.extract(request));
    }

    @Test
    void extractShouldAcceptSchemeInAnyCase() {
        MockHttpServletRequest request = requestWith("basic " + encode("John.Smith:secret"));

        assertEquals("John.Smith", extractor.extract(request).username());
    }

    @Test
    void extractShouldFailWhenHeaderIsMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertThrows(AuthenticationException.class, () -> extractor.extract(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer token", "Basic not-base64!", "Basic Sm9obg=="})
    void extractShouldFailWhenHeaderIsMalformed(String header) {
        MockHttpServletRequest request = requestWith(header);

        assertThrows(AuthenticationException.class, () -> extractor.extract(request));
    }

    private static MockHttpServletRequest requestWith(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, authorization);
        return request;
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
