package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    private AuthenticationServiceImpl authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationServiceImpl();
        authenticationService.setTraineeDao(traineeDao);
        authenticationService.setTrainerDao(trainerDao);
    }

    @Test
    void authenticateTraineeShouldReturnTraineeWhenPasswordMatches() {
        Trainee trainee = trainee("John.Smith");
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        assertSame(trainee, authenticationService.authenticateTrainee(credentials("John.Smith")));
    }

    @Test
    void authenticateTraineeShouldFailWhenPasswordDoesNotMatch() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee("John.Smith")));
        Credentials wrongPassword = new Credentials("John.Smith", "wrong");

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticateTrainee(wrongPassword));
    }

    @Test
    void authenticateTraineeShouldFailWhenUsernameIsUnknown() {
        when(traineeDao.findByUsername("Unknown.User")).thenReturn(Optional.empty());
        Credentials unknown = credentials("Unknown.User");

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticateTrainee(unknown));
    }

    @Test
    void authenticateTrainerShouldReturnTrainerWhenPasswordMatches() {
        Trainer trainer = trainer("Maria.Lopez");
        when(trainerDao.findByUsername("Maria.Lopez")).thenReturn(Optional.of(trainer));

        assertSame(trainer, authenticationService.authenticateTrainer(credentials("Maria.Lopez")));
    }

    @Test
    void authenticateTrainerShouldFailWhenPasswordIsMissing() {
        when(trainerDao.findByUsername("Maria.Lopez")).thenReturn(Optional.of(trainer("Maria.Lopez")));
        Credentials withoutPassword = new Credentials("Maria.Lopez", null);

        assertThrows(AuthenticationException.class, () -> authenticationService.authenticateTrainer(withoutPassword));
    }

    @Test
    void authenticateShouldRejectMissingCredentials() {
        assertThrows(IllegalArgumentException.class, () -> authenticationService.authenticateTrainer(null));
        verifyNoInteractions(trainerDao);
    }
}
