package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.UserBlockedException;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.UserService;
import com.crm.gym.web.security.AuthorizationInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String LOGIN = """
            {"username":"John.Smith","password":"aB3dE5fG7h"}""";
    private static final String CHANGE_PASSWORD = """
            {"username":"John.Smith","oldPassword":"aB3dE5fG7h","newPassword":"N3wPassword"}""";
    private static final Credentials CREDENTIALS = new Credentials("John.Smith", "aB3dE5fG7h");
    private static final AuthenticatedUser JOHN = new AuthenticatedUser("John.Smith", UserRole.TRAINEE);

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.mockMvc(new AuthController(authenticationService, userService));
    }

    @Test
    void loginShouldReturnTokenWhenCredentialsAreValid() throws Exception {
        when(authenticationService.login(CREDENTIALS)).thenReturn("signed.jwt.token");

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("signed.jwt.token"));
    }

    @Test
    void loginShouldReturnUnauthorizedWithBearerChallengeWhenCredentialsAreInvalid() throws Exception {
        when(authenticationService.login(CREDENTIALS)).thenThrow(new AuthenticationException());

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer realm=\"gym-crm\""))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void loginShouldReturnLockedWhenUserIsBlocked() throws Exception {
        when(authenticationService.login(CREDENTIALS)).thenThrow(new UserBlockedException());

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isLocked());
    }

    @Test
    void loginShouldRejectMissingPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"John.Smith\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(authenticationService);
    }

    @Test
    void changePasswordShouldCheckOldPasswordOfTheAuthenticatedUser() throws Exception {
        mockMvc.perform(changePassword(CHANGE_PASSWORD, JOHN)).andExpect(status().isOk());

        verify(userService).changePassword(CREDENTIALS, "N3wPassword");
    }

    @Test
    void changePasswordShouldRejectPasswordOfAnotherUser() throws Exception {
        mockMvc.perform(changePassword(CHANGE_PASSWORD, new AuthenticatedUser("Jane.Doe", UserRole.TRAINEE)))
                .andExpect(status().isForbidden());
        verifyNoInteractions(userService);
    }

    @Test
    void changePasswordShouldReturnUnauthorizedWhenOldPasswordIsWrong() throws Exception {
        doThrow(new AuthenticationException()).when(userService).changePassword(CREDENTIALS, "N3wPassword");

        mockMvc.perform(changePassword(CHANGE_PASSWORD, JOHN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void changePasswordShouldRejectShortNewPassword() throws Exception {
        mockMvc.perform(changePassword(CHANGE_PASSWORD.replace("N3wPassword", "abc"), JOHN))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    private static MockHttpServletRequestBuilder changePassword(String body, AuthenticatedUser user) {
        return put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content(body)
                .requestAttr(AuthorizationInterceptor.AUTHENTICATED_USER, user);
    }
}
