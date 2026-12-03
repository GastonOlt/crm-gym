package com.crm.gym.service.impl;

import com.crm.gym.dao.UserDao;
import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.User;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String USERNAME = "John.Smith";
    private static final Credentials CREDENTIALS = credentials(USERNAME);

    @Mock
    private UserDao userDao;

    @Mock
    private AuthenticationService authenticationService;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        userService.setUserDao(userDao);
        userService.setAuthenticationService(authenticationService);
    }

    @Test
    void changePasswordShouldReplaceStoredPassword() {
        givenAuthenticated();
        User user = givenUser(true);

        userService.changePassword(CREDENTIALS, "N3wPassword");

        assertEquals("N3wPassword", user.getPassword());
    }

    @Test
    void changePasswordShouldFailWhenOldPasswordIsWrong() {
        when(authenticationService.authenticate(CREDENTIALS)).thenThrow(new AuthenticationException());

        assertThrows(AuthenticationException.class, () -> userService.changePassword(CREDENTIALS, "N3wPassword"));
        verifyNoInteractions(userDao);
    }

    @Test
    void changePasswordShouldRejectBlankNewPassword() {
        givenAuthenticated();

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(CREDENTIALS, " "));
        verifyNoInteractions(userDao);
    }

    @Test
    void changePasswordShouldRejectNewPasswordEqualToOldOne() {
        givenAuthenticated();

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(CREDENTIALS, PASSWORD));
        verifyNoInteractions(userDao);
    }

    @Test
    void changeActiveStatusShouldDeactivateActiveUser() {
        User user = givenUser(true);

        userService.changeActiveStatus(USERNAME, false);

        assertFalse(user.isActive());
    }

    @Test
    void changeActiveStatusShouldActivateInactiveUser() {
        User user = givenUser(false);

        userService.changeActiveStatus(USERNAME, true);

        assertTrue(user.isActive());
    }

    @Test
    void changeActiveStatusShouldRejectRepeatedStatusBecauseItIsNotIdempotent() {
        User user = givenUser(true);

        assertThrows(ConflictException.class, () -> userService.changeActiveStatus(USERNAME, true));
        assertTrue(user.isActive());
    }

    @Test
    void changeActiveStatusShouldFailWhenUserDoesNotExist() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.changeActiveStatus(USERNAME, false));
    }

    private void givenAuthenticated() {
        when(authenticationService.authenticate(CREDENTIALS)).thenReturn(new AuthenticatedUser(USERNAME,
                UserRole.TRAINEE));
    }

    private User givenUser(boolean active) {
        User user = user(USERNAME);
        user.setActive(active);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        return user;
    }
}
