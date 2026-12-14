package com.crm.gym.web.exception;

import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.exception.UserBlockedException;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.logging.TransactionIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String BEARER_CHALLENGE = "Bearer realm=\"gym-crm\"";
    private static final String INVALID_TOKEN_MESSAGE = "Missing, invalid or expired token";

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindingErrors(BindException exception, HttpServletRequest request) {
        List<String> details = exception.getBindingResult().getAllErrors().stream()
                .map(GlobalExceptionHandler::describe)
                .toList();
        return respond(HttpStatus.BAD_REQUEST, "Validation failed", details, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST, "Malformed or missing request body", null, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException exception,
                                                               HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST, exception.getMessage(), null, request);
    }

    @ExceptionHandler({AuthenticationException.class, org.springframework.security.core.AuthenticationException.class})
    public ResponseEntity<ErrorResponse> handleAuthentication(Exception exception, HttpServletRequest request) {
        String message = exception instanceof AuthenticationException ? exception.getMessage() : INVALID_TOKEN_MESSAGE;
        ResponseEntity<ErrorResponse> response = respond(HttpStatus.UNAUTHORIZED, message, null, request);
        return ResponseEntity.status(response.getStatusCode())
                .header(HttpHeaders.WWW_AUTHENTICATE, BEARER_CHALLENGE)
                .body(response.getBody());
    }

    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<ErrorResponse> handleUserBlocked(UserBlockedException exception,
                                                           HttpServletRequest request) {
        return respond(HttpStatus.LOCKED, exception.getMessage(), null, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException exception,
                                                            HttpServletRequest request) {
        return respond(HttpStatus.FORBIDDEN, exception.getMessage(), null, request);
    }

    @ExceptionHandler({EntityNotFoundException.class, NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(Exception exception, HttpServletRequest request) {
        String message = exception instanceof EntityNotFoundException ? exception.getMessage() : "Resource not found";
        return respond(HttpStatus.NOT_FOUND, message, null, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException exception,
                                                                  HttpServletRequest request) {
        return respond(HttpStatus.METHOD_NOT_ALLOWED,
                "Method " + exception.getMethod() + " is not supported for this resource", null, request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpServletRequest request) {
        return respond(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type must be application/json", null, request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException exception, HttpServletRequest request) {
        return respond(HttpStatus.CONFLICT, exception.getMessage(), null, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Unexpected error processing {} {}", request.getMethod(), request.getRequestURI(), exception);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error, please contact support", null, request);
    }

    private static ResponseEntity<ErrorResponse> respond(HttpStatus status, String message, List<String> details,
                                                         HttpServletRequest request) {
        if (status.is4xxClientError()) {
            log.warn("Request {} {} rejected with {}: {}{}", request.getMethod(), request.getRequestURI(),
                    status.value(), message, details == null ? "" : " " + details);
        }
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message,
                request.getRequestURI(), MDC.get(TransactionIdFilter.MDC_KEY), details);
        return ResponseEntity.status(status).body(body);
    }

    private static String describe(ObjectError error) {
        if (error instanceof FieldError fieldError) {
            String message = fieldError.isBindingFailure() ? "invalid value" : fieldError.getDefaultMessage();
            return fieldError.getField() + ": " + message;
        }
        return error.getObjectName() + ": " + error.getDefaultMessage();
    }
}
