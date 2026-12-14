package com.crm.gym.service.impl;

import com.crm.gym.dao.UserDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        userService.setUserDao(userDao);
        userService.setPasswordEncoder(passwordEncoder);
    }

    @Test
    void changePasswordShouldStoreHashOfNewPassword() {
        User user = givenUserWithHashedPassword();

        userService.changePassword(CREDENTIALS, "N3wPassword");

        assertNotEquals("N3wPassword", user.getPassword());
        assertTrue(passwordEncoder.matches("N3wPassword", user.getPassword()));
    }

    @Test
    void changePasswordShouldFailWhenOldPasswordIsWrong() {
        User user = givenUserWithHashedPassword();
        String storedHash = user.getPassword();

        assertThrows(AuthenticationException.class,
                () -> userService.changePassword(new Credentials(USERNAME, "wrong"), "N3wPassword"));
        assertEquals(storedHash, user.getPassword());
    }

    @Test
    void changePasswordShouldFailWhenUserDoesNotExist() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> userService.changePassword(CREDENTIALS, "N3wPassword"));
    }

    @Test
    void changePasswordShouldRejectBlankNewPassword() {
        givenUserWithHashedPassword();

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(CREDENTIALS, " "));
    }

    @Test
    void changePasswordShouldRejectNewPasswordEqualToOldOne() {
        givenUserWithHashedPassword();

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(CREDENTIALS, PASSWORD));
    }

    @Test
    void changePasswordShouldRejectMissingCredentials() {
        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(null, "N3wPassword"));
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

    private User givenUserWithHashedPassword() {
        User user = givenUser(true);
        user.setPassword(passwordEncoder.encode(PASSWORD));
        return user;
    }

    private User givenUser(boolean active) {
        User user = user(USERNAME);
        user.setActive(active);
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        return user;
    }
}
