package com.crm.gym.web.security;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.model.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthorizationInterceptorTest {

    private static final AuthenticatedUser TRAINEE = new AuthenticatedUser("John.Smith", UserRole.TRAINEE);

    private final AuthorizationInterceptor interceptor = new AuthorizationInterceptor();
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void preHandleShouldSkipRequestsWithoutAuthenticatedUserBecauseTheyArePublic() throws Exception {
        assertTrue(interceptor.preHandle(request, response, handler(new TraineeHandlers(), "profile")));
        assertNull(request.getAttribute(AuthorizationInterceptor.AUTHENTICATED_USER));
    }

    @Test
    void preHandleShouldSkipAnonymousUsers() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("key", "anonymousUser",
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertTrue(interceptor.preHandle(request, response, handler(new TraineeHandlers(), "profile")));
        assertNull(request.getAttribute(AuthorizationInterceptor.AUTHENTICATED_USER));
    }

    @Test
    void preHandleShouldSkipHandlersThatAreNotControllerMethods() {
        givenAuthenticated(TRAINEE);

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void preHandleShouldExposeAuthenticatedOwnerOfTheResource() throws Exception {
        givenAuthenticated(TRAINEE);
        withPathUsername("John.Smith");

        assertTrue(interceptor.preHandle(request, response, handler(new TraineeHandlers(), "profile")));
        assertEquals(TRAINEE, request.getAttribute(AuthorizationInterceptor.AUTHENTICATED_USER));
    }

    @Test
    void preHandleShouldAllowAnyRoleWhenControllerHasNoRequiredRole() throws Exception {
        givenAuthenticated(new AuthenticatedUser("Maria.Lopez", UserRole.TRAINER));

        assertTrue(interceptor.preHandle(request, response, handler(new SharedHandlers(), "list")));
    }

    @Test
    void preHandleShouldRejectUserWithAnotherRole() throws Exception {
        givenAuthenticated(new AuthenticatedUser("Maria.Lopez", UserRole.TRAINER));
        withPathUsername("Maria.Lopez");
        HandlerMethod handler = handler(new TraineeHandlers(), "profile");

        assertThrows(AccessDeniedException.class, () -> interceptor.preHandle(request, response, handler));
    }

    @Test
    void preHandleShouldRejectAccessToAnotherUsersResource() throws Exception {
        givenAuthenticated(TRAINEE);
        withPathUsername("Jane.Doe");
        HandlerMethod handler = handler(new TraineeHandlers(), "profile");

        assertThrows(AccessDeniedException.class, () -> interceptor.preHandle(request, response, handler));
    }

    private static void givenAuthenticated(AuthenticatedUser user) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                user.username(), null, AuthorityUtils.createAuthorityList("ROLE_" + user.role().name())));
    }

    private void withPathUsername(String username) {
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("username", username));
    }

    private static HandlerMethod handler(Object bean, String method) throws NoSuchMethodException {
        return new HandlerMethod(bean, bean.getClass().getDeclaredMethod(method));
    }

    @RequiredRole(UserRole.TRAINEE)
    static class TraineeHandlers {

        void profile() {
        }
    }

    static class SharedHandlers {

        void list() {
        }
    }
}
