package com.crm.gym.web.security;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationInterceptorTest {

    private static final Credentials CREDENTIALS = new Credentials("John.Smith", "secret");
    private static final AuthenticatedUser TRAINEE = new AuthenticatedUser("John.Smith", UserRole.TRAINEE);

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private BasicAuthCredentialsExtractor credentialsExtractor;

    private AuthenticationInterceptor interceptor;
    private MockHttpServletRequest request;
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @BeforeEach
    void setUp() {
        interceptor = new AuthenticationInterceptor(authenticationService, credentialsExtractor);
        request = new MockHttpServletRequest();
    }

    @Test
    void preHandleShouldSkipPublicEndpoints() throws Exception {
        assertTrue(interceptor.preHandle(request, response, handler(new TraineeHandlers(), "register")));
        verifyNoInteractions(authenticationService, credentialsExtractor);
    }

    @Test
    void preHandleShouldSkipHandlersThatAreNotControllerMethods() {
        assertTrue(interceptor.preHandle(request, response, new Object()));
        verifyNoInteractions(authenticationService, credentialsExtractor);
    }

    @Test
    void preHandleShouldExposeAuthenticatedOwnerOfTheResource() throws Exception {
        givenAuthenticated(TRAINEE);
        withPathUsername("John.Smith");

        assertTrue(interceptor.preHandle(request, response, handler(new TraineeHandlers(), "profile")));
        assertEquals(TRAINEE, request.getAttribute(AuthenticationInterceptor.AUTHENTICATED_USER));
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

    @Test
    void preHandleShouldPropagateAuthenticationFailure() throws Exception {
        when(credentialsExtractor.extract(request)).thenReturn(CREDENTIALS);
        when(authenticationService.authenticate(CREDENTIALS)).thenThrow(new AuthenticationException());
        HandlerMethod handler = handler(new TraineeHandlers(), "profile");

        assertThrows(AuthenticationException.class, () -> interceptor.preHandle(request, response, handler));
    }

    private void givenAuthenticated(AuthenticatedUser user) {
        when(credentialsExtractor.extract(request)).thenReturn(CREDENTIALS);
        when(authenticationService.authenticate(CREDENTIALS)).thenReturn(user);
    }

    private void withPathUsername(String username) {
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("username", username));
    }

    private static HandlerMethod handler(Object bean, String method) throws NoSuchMethodException {
        return new HandlerMethod(bean, bean.getClass().getDeclaredMethod(method));
    }

    @RequiredRole(UserRole.TRAINEE)
    static class TraineeHandlers {

        @PublicEndpoint
        void register() {
        }

        void profile() {
        }
    }

    static class SharedHandlers {

        void list() {
        }
    }
}
