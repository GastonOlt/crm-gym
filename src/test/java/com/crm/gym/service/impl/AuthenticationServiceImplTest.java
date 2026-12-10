package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.UserDao;
import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.model.UserRole;
import com.crm.gym.metrics.GymMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    private static final String USERNAME = "John.Smith";

    @Mock
    private UserDao userDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private GymMetrics gymMetrics;

    private AuthenticationServiceImpl authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationServiceImpl();
        authenticationService.setUserDao(userDao);
        authenticationService.setTraineeDao(traineeDao);
        authenticationService.setTrainerDao(trainerDao);
        authenticationService.setGymMetrics(gymMetrics);
    }

    @Test
    void authenticateShouldResolveTraineeRole() {
        givenUser();
        when(traineeDao.existsByUsername(USERNAME)).thenReturn(true);

        AuthenticatedUser authenticated = authenticationService.authenticate(credentials(USERNAME));

        assertEquals(new AuthenticatedUser(USERNAME, UserRole.TRAINEE), authenticated);

        verify(gymMetrics).authenticationSucceeded();
        verifyNoInteractions(trainerDao);
    }

    @Test
    void authenticateShouldResolveTrainerRole() {
        givenUser();
        when(traineeDao.existsByUsername(USERNAME)).thenReturn(false);
        when(trainerDao.existsByUsername(USERNAME)).thenReturn(true);

        assertEquals(UserRole.TRAINER, authenticationService.authenticate(credentials(USERNAME)).role());
    }

    @Test
    void authenticateShouldFailWhenPasswordDoesNotMatch() {
        givenUser();
        Credentials wrongPassword = new Credentials(USERNAME, "wrong");

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticate(wrongPassword));
        verifyNoInteractions(traineeDao, trainerDao);
        verify(gymMetrics).authenticationFailed();
    }

    @Test
    void authenticateShouldFailWhenUserDoesNotExist() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.empty());
        Credentials credentials = credentials(USERNAME);

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticate(credentials));
    }

    @Test
    void authenticateShouldFailWhenUserHasNoProfile() {
        givenUser();
        Credentials credentials = credentials(USERNAME);

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticate(credentials));
    }

    @Test
    void authenticateShouldRejectMissingCredentials() {
        assertThrows(IllegalArgumentException.class, () -> authenticationService.authenticate(null));
        verifyNoInteractions(userDao);
    }

    private void givenUser() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user(USERNAME)));
    }
}
