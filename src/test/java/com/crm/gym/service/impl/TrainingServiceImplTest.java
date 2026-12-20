package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.workload.ActionType;
import com.crm.gym.workload.TrainerWorkloadEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static com.crm.gym.support.TestEntities.trainingType;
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

    private static final String TRAINEE = "John.Smith";
    private static final String TRAINER = "Maria.Lopez";
    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);
    private static final TrainingType YOGA_TYPE = trainingType(2L, YOGA);

    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private GymMetrics gymMetrics;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingServiceImpl();
        trainingService.setTrainingDao(trainingDao);
        trainingService.setTraineeDao(traineeDao);
        trainingService.setTrainerDao(trainerDao);
        trainingService.setGymMetrics(gymMetrics);
        trainingService.setEventPublisher(eventPublisher);
    }

    @Test
    void createShouldLinkParticipantsUseTrainerSpecializationAndAssignTrainer() {
        Trainee trainee = givenTrainee();
        Trainer trainer = givenTrainer();
        Training training = newTraining();
        when(trainingDao.save(training)).thenReturn(training);

        Training created = trainingService.create(TRAINEE, TRAINER, training);

        assertSame(trainee, created.getTrainee());
        assertSame(trainer, created.getTrainer());
        assertSame(YOGA_TYPE, created.getTrainingType());
        assertTrue(trainee.getTrainers().contains(trainer));

        verify(gymMetrics).trainingCreated();
    }

    @Test
    void createShouldNotifyTheTrainerWorkload() {
        givenTrainee();
        givenTrainer();
        Training training = newTraining();
        when(trainingDao.save(training)).thenReturn(training);

        trainingService.create(TRAINEE, TRAINER, training);

        verify(eventPublisher).publishEvent(new TrainerWorkloadEvent(TRAINER, "John", "Smith", true, DATE, 60,
                ActionType.ADD));
    }

    @Test
    void createShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.findByUsername(TRAINEE)).thenReturn(Optional.empty());
        Training training = newTraining();

        assertThrows(EntityNotFoundException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void createShouldFailWhenTrainerDoesNotExist() {
        givenTrainee();
        when(trainerDao.findByUsername(TRAINER)).thenReturn(Optional.empty());
        Training training = newTraining();

        assertThrows(EntityNotFoundException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void createShouldRejectInactiveTrainee() {
        givenTrainee().getUser().setActive(false);
        givenTrainer();
        Training training = newTraining();

        assertThrows(ConflictException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldRejectInactiveTrainer() {
        givenTrainee();
        givenTrainer().getUser().setActive(false);
        Training training = newTraining();

        assertThrows(ConflictException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verify(trainingDao, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void createShouldRejectTrainingWithoutName() {
        Training training = newTraining();
        training.setTrainingName(" ");

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verifyNoInteractions(traineeDao, trainerDao, trainingDao);
    }

    @Test
    void createShouldRejectTrainingWithoutDate() {
        Training training = newTraining();
        training.setTrainingDate(null);

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verifyNoInteractions(traineeDao, trainerDao, trainingDao);
    }

    @Test
    void createShouldRejectNonPositiveDuration() {
        Training training = newTraining();
        training.setTrainingDuration(0);

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(TRAINEE, TRAINER, training));
        verifyNoInteractions(traineeDao, trainerDao, trainingDao);
    }

    @Test
    void createShouldRejectMissingTrainerUsername() {
        Training training = newTraining();

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(TRAINEE, null, training));
        verifyNoInteractions(traineeDao, trainerDao, trainingDao);
    }

    @Test
    void getTraineeTrainingsShouldQueryWithCriteria() {
        TraineeTrainingCriteria criteria = new TraineeTrainingCriteria(DATE, null, TRAINER, YOGA);
        List<Training> trainings = List.of(newTraining());
        when(trainingDao.findTraineeTrainings(TRAINEE, criteria)).thenReturn(trainings);

        assertEquals(trainings, trainingService.getTraineeTrainings(TRAINEE, criteria));
    }

    @Test
    void getTraineeTrainingsShouldRejectMissingCriteria() {
        assertThrows(IllegalArgumentException.class, () -> trainingService.getTraineeTrainings(TRAINEE, null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void getTrainerTrainingsShouldQueryWithCriteria() {
        TrainerTrainingCriteria criteria = new TrainerTrainingCriteria(null, DATE, TRAINEE);
        List<Training> trainings = List.of(newTraining());
        when(trainingDao.findTrainerTrainings(TRAINER, criteria)).thenReturn(trainings);

        assertEquals(trainings, trainingService.getTrainerTrainings(TRAINER, criteria));
    }

    @Test
    void getTrainerTrainingsShouldRejectMissingCriteria() {
        assertThrows(IllegalArgumentException.class, () -> trainingService.getTrainerTrainings(TRAINER, null));
        verifyNoInteractions(trainingDao);
    }

    private Trainee givenTrainee() {
        Trainee trainee = trainee(TRAINEE);
        when(traineeDao.findByUsername(TRAINEE)).thenReturn(Optional.of(trainee));
        return trainee;
    }

    private Trainer givenTrainer() {
        Trainer trainer = trainer(TRAINER);
        trainer.setSpecialization(YOGA_TYPE);
        when(trainerDao.findByUsername(TRAINER)).thenReturn(Optional.of(trainer));
        return trainer;
    }

    private static Training newTraining() {
        Training training = training(YOGA, DATE);
        training.setTrainingType(null);
        return training;
    }
}
