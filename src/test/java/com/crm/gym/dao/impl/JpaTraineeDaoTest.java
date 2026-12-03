package com.crm.gym.dao.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.User;
import com.crm.gym.support.JpaDaoTest;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainee;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaTraineeDaoTest extends JpaDaoTest {

    @Autowired
    private TraineeDao traineeDao;

    @Test
    void saveShouldPersistTraineeTogetherWithItsUser() {
        Trainee saved = traineeDao.save(trainee("John.Smith"));
        flushAndClear();

        assertNotNull(saved.getId());
        assertNotNull(saved.getUser().getId());
        assertEquals(1, count(Trainee.class));
        assertEquals(1, count(User.class));
    }

    @Test
    void findByUsernameShouldFetchUserWithoutLoadingTrainers() {
        Trainee trainee = persistTrainee("John.Smith");
        trainee.getTrainers().add(persistTrainer("Maria.Lopez", YOGA));
        flushAndClear();

        Trainee found = traineeDao.findByUsername("John.Smith").orElseThrow();

        assertEquals(trainee.getId(), found.getId());
        assertTrue(Hibernate.isInitialized(found.getUser()));
        assertFalse(Hibernate.isInitialized(found.getTrainers()));
    }

    @Test
    void findWithTrainersByUsernameShouldFetchTrainersWithUserAndSpecialization() {
        Trainee trainee = persistTrainee("John.Smith");
        trainee.getTrainers().add(persistTrainer("Maria.Lopez", YOGA));
        flushAndClear();

        Trainee found = traineeDao.findWithTrainersByUsername("John.Smith").orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getTrainers()));
        Trainer trainer = found.getTrainers().iterator().next();
        assertTrue(Hibernate.isInitialized(trainer.getUser()));
        assertTrue(Hibernate.isInitialized(trainer.getSpecialization()));
    }

    @Test
    void findWithTrainersByUsernameShouldReturnTraineeWithoutTrainers() {
        persistTrainee("John.Smith");
        flushAndClear();

        assertTrue(traineeDao.findWithTrainersByUsername("John.Smith").orElseThrow().getTrainers().isEmpty());
    }

    @Test
    void findByUsernameShouldReturnEmptyWhenUsernameIsUnknown() {
        persistTrainee("John.Smith");

        assertTrue(traineeDao.findByUsername("Unknown.User").isEmpty());
    }

    @Test
    void deleteShouldCascadeToUserTrainingsAndTrainerLinks() {
        Trainee trainee = persistTrainee("John.Smith");
        Trainer trainer = persistTrainer("Maria.Lopez", YOGA);
        trainee.getTrainers().add(trainer);
        persistTraining(trainee, trainer, YOGA, LocalDate.of(2026, 1, 10));
        persistTraining(trainee, trainer, YOGA, LocalDate.of(2026, 1, 20));
        flushAndClear();

        traineeDao.delete(traineeDao.findByUsername("John.Smith").orElseThrow());
        flushAndClear();

        assertEquals(0, count(Trainee.class));
        assertEquals(0, count(Training.class));
        assertEquals(1, count(Trainer.class));
        assertEquals(1, count(User.class));
    }

    @Test
    void existsByUsernameShouldBeTrueOnlyForTrainees() {
        persistTrainee("John.Smith");
        persistTrainer("Maria.Lopez", YOGA);

        assertTrue(traineeDao.existsByUsername("John.Smith"));
        assertFalse(traineeDao.existsByUsername("Maria.Lopez"));
    }
}
