package com.crm.gym.web.security;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    public static final String AUTHENTICATED_USER = "com.crm.gym.authenticatedUser";

    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);
    private static final String USERNAME_VARIABLE = "username";

    private final AuthenticationService authenticationService;
    private final BasicAuthCredentialsExtractor credentialsExtractor;

    public AuthenticationInterceptor(AuthenticationService authenticationService,
                                     BasicAuthCredentialsExtractor credentialsExtractor) {
        this.authenticationService = authenticationService;
        this.credentialsExtractor = credentialsExtractor;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod) || handlerMethod.hasMethodAnnotation(PublicEndpoint.class)) {
            return true;
        }
        AuthenticatedUser user = authenticationService.authenticate(credentialsExtractor.extract(request));
        authorize(user, handlerMethod, request);
        request.setAttribute(AUTHENTICATED_USER, user);
        log.debug("Request authorized: username={}, role={}", user.username(), user.role());
        return true;
    }

    private static void authorize(AuthenticatedUser user, HandlerMethod handlerMethod, HttpServletRequest request) {
        RequiredRole requiredRole = handlerMethod.getBeanType().getAnnotation(RequiredRole.class);
        if (requiredRole != null && requiredRole.value() != user.role()) {
            throw accessDenied(user, "a " + requiredRole.value().name().toLowerCase() + " profile is required");
        }
        String pathUsername = pathVariables(request).get(USERNAME_VARIABLE);
        if (pathUsername != null && !pathUsername.equals(user.username())) {
            throw accessDenied(user, "a user can only access its own profile");
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> pathVariables(HttpServletRequest request) {
        Object variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        return variables == null ? Map.of() : (Map<String, String>) variables;
    }

    private static AccessDeniedException accessDenied(AuthenticatedUser user, String reason) {
        log.warn("Access denied: username={}, reason={}", user.username(), reason);
        return new AccessDeniedException("Access denied: " + reason);
    }
}
