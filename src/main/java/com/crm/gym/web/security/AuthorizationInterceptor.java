package com.crm.gym.web.security;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.security.RoleAuthorities;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    public static final String AUTHENTICATED_USER = "com.crm.gym.authenticatedUser";

    private static final Logger log = LoggerFactory.getLogger(AuthorizationInterceptor.class);
    private static final String USERNAME_VARIABLE = "username";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(handler instanceof HandlerMethod handlerMethod) || !isAuthenticated(authentication)) {
            return true;
        }
        AuthenticatedUser user = new AuthenticatedUser(authentication.getName(), RoleAuthorities.roleOf(authentication));
        authorize(user, handlerMethod, request);
        request.setAttribute(AUTHENTICATED_USER, user);
        log.debug("Request authorized: username={}, role={}", user.username(), user.role());
        return true;
    }

    private static boolean isAuthenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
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
