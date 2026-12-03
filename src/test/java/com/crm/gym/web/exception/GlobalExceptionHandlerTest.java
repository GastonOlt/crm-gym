package com.crm.gym.web.exception;

import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.logging.TransactionIdFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.NoHandlerFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/trainings");

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void unexpectedErrorShouldHideItsDetailsAndKeepTransactionId() {
        MDC.put(TransactionIdFilter.MDC_KEY, "tx-1");

        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(
                new IllegalStateException("database password leaked"), request);

        ErrorResponse body = response.getBody();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected error, please contact support", body.message());
        assertEquals("tx-1", body.transactionId());
        assertEquals("/api/v1/trainings", body.path());
    }

    @Test
    void unsupportedMethodShouldReturnMethodNotAllowed() {
        ResponseEntity<ErrorResponse> response = handler.handleMethodNotSupported(
                new HttpRequestMethodNotSupportedException("DELETE"), request);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertEquals("Method DELETE is not supported for this resource", response.getBody().message());
    }

    @Test
    void unknownEndpointShouldReturnNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(
                new NoHandlerFoundException("GET", "/api/v1/unknown", HttpHeaders.EMPTY), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Resource not found", response.getBody().message());
    }
}
