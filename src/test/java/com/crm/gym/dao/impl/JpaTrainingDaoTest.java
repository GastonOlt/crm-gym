package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.support.JpaDaoTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JpaTrainingDaoTest extends JpaDaoTest {

    private static final LocalDate JANUARY = LocalDate.of(2026, 1, 15);
    private static final LocalDate FEBRUARY = LocalDate.of(2026, 2, 15);
    private static final LocalDate MARCH = LocalDate.of(2026, 3, 15);

    @Autowired
    private TrainingDao trainingDao;

    @BeforeEach
    void setUp() {
        Trainee john = persistTrainee("John.Smith");
        Trainee jane = persistTrainee("Jane.Doe");
        Trainer maria = persistTrainer("Maria.Lopez", YOGA);
        Trainer carlos = persistTrainer("Carlos.Diaz", FITNESS);
        persistTraining(john, maria, YOGA, JANUARY);
        persistTraining(john, carlos, FITNESS, FEBRUARY);
        persistTraining(john, maria, YOGA, MARCH);
        persistTraining(jane, maria, YOGA, FEBRUARY);
        flushAndClear();
    }

    @Test
    void saveShouldAssignIdToTraining() {
        Trainee trainee = persistTrainee("Mark.Twain");
        Trainer trainer = persistTrainer("Anna.White", YOGA);
        Training training = training(YOGA, JANUARY);
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType(YOGA));

        assertNotNull(trainingDao.save(training).getId());
    }

    @Test
    void findTraineeTrainingsShouldReturnEveryTraineeTrainingWhenAllCriteriaAreNull() {
        List<Training> found = trainingDao.findTraineeTrainings("John.Smith",
                new TraineeTrainingCriteria(null, null, null, null));

        assertEquals(List.of(JANUARY, FEBRUARY, MARCH), datesOf(found));
    }

    @Test
    void findTraineeTrainingsShouldFilterByDateRange() {
        List<Training> found = trainingDao.findTraineeTrainings("John.Smith",
                new TraineeTrainingCriteria(FEBRUARY, MARCH.minusDays(1), null, null));

        assertEquals(List.of(FEBRUARY), datesOf(found));
    }

    @Test
    void findTraineeTrainingsShouldFilterByTrainerUsername() {
        List<Training> found = trainingDao.findTraineeTrainings("John.Smith",
                new TraineeTrainingCriteria(null, null, "Carlos.Diaz", null));

        assertEquals(List.of(FEBRUARY), datesOf(found));
    }

    @Test
    void findTraineeTrainingsShouldFilterByTrainingType() {
        List<Training> found = trainingDao.findTraineeTrainings("John.Smith",
                new TraineeTrainingCriteria(null, null, null, YOGA));

        assertEquals(List.of(JANUARY, MARCH), datesOf(found));
    }

    @Test
    void findTrainerTrainingsShouldReturnEveryTrainerTrainingWhenAllCriteriaAreNull() {
        List<Training> found = trainingDao.findTrainerTrainings("Maria.Lopez",
                new TrainerTrainingCriteria(null, null, null));

        assertEquals(3, found.size());
    }

    @Test
    void findTrainerTrainingsShouldFilterByTraineeUsernameAndDates() {
        List<Training> found = trainingDao.findTrainerTrainings("Maria.Lopez",
                new TrainerTrainingCriteria(JANUARY, FEBRUARY, "John.Smith"));

        assertEquals(List.of(JANUARY), datesOf(found));
    }

    private static List<LocalDate> datesOf(List<Training> trainings) {
        return trainings.stream().map(Training::getTrainingDate).toList();
    }
}
