package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.UserService;
import com.crm.gym.web.security.AuthenticationInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String CHANGE_PASSWORD = """
            {"username":"John.Smith","oldPassword":"aB3dE5fG7h","newPassword":"N3wPassword"}""";

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.mockMvc(new AuthController(userService));
    }

    @Test
    void loginShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/auth/login").requestAttr(AuthenticationInterceptor.AUTHENTICATED_USER,
                        new AuthenticatedUser("John.Smith", UserRole.TRAINEE)))
                .andExpect(status().isOk());
    }

    @Test
    void changePasswordShouldAuthenticateWithOldPassword() throws Exception {
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content(CHANGE_PASSWORD))
                .andExpect(status().isOk());

        verify(userService).changePassword(new Credentials("John.Smith", "aB3dE5fG7h"), "N3wPassword");
    }

    @Test
    void changePasswordShouldReturnUnauthorizedWhenOldPasswordIsWrong() throws Exception {
        doThrow(new AuthenticationException()).when(userService)
                .changePassword(new Credentials("John.Smith", "aB3dE5fG7h"), "N3wPassword");

        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content(CHANGE_PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"gym-crm\""))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void changePasswordShouldRejectShortNewPassword() throws Exception {
        mockMvc.perform(put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON)
                        .content(CHANGE_PASSWORD.replace("N3wPassword", "abc")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }
}
