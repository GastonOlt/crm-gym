package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    private static final Credentials TRAINEE_CREDENTIALS = credentials("John.Smith");
    private static final Credentials TRAINER_CREDENTIALS = credentials("Maria.Lopez");
    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private AuthenticationService authenticationService;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingServiceImpl();
        trainingService.setTrainingDao(trainingDao);
        trainingService.setTrainerDao(trainerDao);
        trainingService.setAuthenticationService(authenticationService);
    }

    @Test
    void createShouldLinkTraineeTrainerAndSpecializationAndAssignTrainer() {
        Trainee trainee = trainee("John.Smith");
        Trainer trainer = trainer("Maria.Lopez");
        Training training = training(YOGA, DATE);
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee);
        when(trainerDao.findByUsername("Maria.Lopez")).thenReturn(Optional.of(trainer));
        when(trainingDao.save(training)).thenReturn(training);

        Training created = trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training);

        assertSame(trainee, created.getTrainee());
        assertSame(trainer, created.getTrainer());
        assertSame(trainer.getSpecialization(), created.getTrainingType());
        assertTrue(trainee.getTrainers().contains(trainer));
    }

    @Test
    void createShouldFailWhenTrainerIsUnknown() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        when(trainerDao.findByUsername("Unknown.Trainer")).thenReturn(Optional.empty());
        Training training = training(YOGA, DATE);

        assertThrows(EntityNotFoundException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Unknown.Trainer", training));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldRejectTrainingTypeDifferentFromTrainerSpecialization() {
        Trainee trainee = trainee("John.Smith");
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee);
        when(trainerDao.findByUsername("Maria.Lopez")).thenReturn(Optional.of(trainer("Maria.Lopez")));
        Training training = training(FITNESS, DATE);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        assertTrue(trainee.getTrainers().isEmpty());
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldRejectInactiveTrainer() {
        Trainer trainer = trainer("Maria.Lopez");
        trainer.getUser().setActive(false);
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        when(trainerDao.findByUsername("Maria.Lopez")).thenReturn(Optional.of(trainer));
        Training training = training(YOGA, DATE);

        assertThrows(IllegalStateException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldRejectInactiveTrainee() {
        Trainee trainee = trainee("John.Smith");
        trainee.getUser().setActive(false);
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee);
        Training training = training(YOGA, DATE);

        assertThrows(IllegalStateException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        verifyNoInteractions(trainingDao, trainerDao);
    }

    @Test
    void createShouldRejectTrainingWhenDurationIsNotPositive() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        Training training = training(YOGA, DATE);
        training.setTrainingDuration(0);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        verifyNoInteractions(trainingDao, trainerDao);
    }

    @Test
    void createShouldRejectTrainingWhenDateIsMissing() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        Training training = training(YOGA, null);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        verifyNoInteractions(trainingDao, trainerDao);
    }

    @Test
    void createShouldRejectBlankTrainerUsername() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        Training training = training(YOGA, DATE);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, " ", training));
        verifyNoInteractions(trainingDao, trainerDao);
    }

    @Test
    void createShouldNotTouchStorageWhenAuthenticationFails() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenThrow(new AuthenticationException());
        Training training = training(YOGA, DATE);

        assertThrows(AuthenticationException.class,
                () -> trainingService.create(TRAINEE_CREDENTIALS, "Maria.Lopez", training));
        verifyNoInteractions(trainingDao, trainerDao);
    }

    @Test
    void getTraineeTrainingsShouldQueryByAuthenticatedTraineeUsername() {
        TraineeTrainingCriteria criteria = new TraineeTrainingCriteria(DATE, null, "Maria.Lopez", YOGA);
        List<Training> trainings = List.of(training(YOGA, DATE));
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));
        when(trainingDao.findTraineeTrainings("John.Smith", criteria)).thenReturn(trainings);

        assertEquals(trainings, trainingService.getTraineeTrainings(TRAINEE_CREDENTIALS, criteria));
    }

    @Test
    void getTraineeTrainingsShouldRejectMissingCriteria() {
        when(authenticationService.authenticateTrainee(TRAINEE_CREDENTIALS)).thenReturn(trainee("John.Smith"));

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.getTraineeTrainings(TRAINEE_CREDENTIALS, null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void getTrainerTrainingsShouldQueryByAuthenticatedTrainerUsername() {
        TrainerTrainingCriteria criteria = new TrainerTrainingCriteria(null, DATE, "John.Smith");
        List<Training> trainings = List.of(training(YOGA, DATE));
        when(authenticationService.authenticateTrainer(TRAINER_CREDENTIALS)).thenReturn(trainer("Maria.Lopez"));
        when(trainingDao.findTrainerTrainings("Maria.Lopez", criteria)).thenReturn(trainings);

        assertEquals(trainings, trainingService.getTrainerTrainings(TRAINER_CREDENTIALS, criteria));
    }
}
