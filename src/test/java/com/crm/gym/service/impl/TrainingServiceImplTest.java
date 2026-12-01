package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    private static final Long TRAINEE_ID = 1L;
    private static final Long TRAINER_ID = 2L;

    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        trainingService = new TrainingServiceImpl();
        trainingService.setTrainingDao(trainingDao);
        trainingService.setTraineeDao(traineeDao);
        trainingService.setTrainerDao(trainerDao);
    }

    @Test
    void createShouldSaveTrainingWhenTraineeAndTrainerExist() {
        Training training = training(TRAINEE_ID, TRAINER_ID);
        when(traineeDao.findById(TRAINEE_ID)).thenReturn(Optional.of(trainee(TRAINEE_ID, "John.Smith")));
        when(trainerDao.findById(TRAINER_ID)).thenReturn(Optional.of(trainer(TRAINER_ID, "Maria.Lopez")));
        when(trainingDao.save(training)).thenReturn(training);

        assertSame(training, trainingService.create(training));
    }

    @Test
    void createShouldFailWhenTraineeDoesNotExist() {
        Training training = training(TRAINEE_ID, TRAINER_ID);
        when(traineeDao.findById(TRAINEE_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.create(training));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldFailWhenTrainerDoesNotExist() {
        Training training = training(TRAINEE_ID, TRAINER_ID);
        when(traineeDao.findById(TRAINEE_ID)).thenReturn(Optional.of(trainee(TRAINEE_ID, "John.Smith")));
        when(trainerDao.findById(TRAINER_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.create(training));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createShouldRejectTrainingWhenDurationIsNotPositive() {
        Training training = training(TRAINEE_ID, TRAINER_ID);
        training.setTrainingDuration(0);

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(training));
        verifyNoInteractions(trainingDao, traineeDao, trainerDao);
    }

    @Test
    void createShouldRejectTrainingWhenNameIsBlank() {
        Training training = training(TRAINEE_ID, TRAINER_ID);
        training.setTrainingName("  ");

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(training));
        verifyNoInteractions(trainingDao, traineeDao, trainerDao);
    }

    @Test
    void createShouldRejectTrainingWhenTraineeIsMissing() {
        Training training = training(null, TRAINER_ID);

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(training));
        verifyNoInteractions(trainingDao, traineeDao, trainerDao);
    }

    @Test
    void selectByIdShouldReturnTrainingProvidedByDao() {
        Training stored = training(1L, TRAINEE_ID, TRAINER_ID);
        when(trainingDao.findById(1L)).thenReturn(Optional.of(stored));

        assertEquals(Optional.of(stored), trainingService.selectById(1L));
    }

    @Test
    void selectAllShouldReturnEveryTrainingProvidedByDao() {
        List<Training> stored = List.of(training(1L, TRAINEE_ID, TRAINER_ID));
        when(trainingDao.findAll()).thenReturn(stored);

        assertEquals(stored, trainingService.selectAll());
    }
}
