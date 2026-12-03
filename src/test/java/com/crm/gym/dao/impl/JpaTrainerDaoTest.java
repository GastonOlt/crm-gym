package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.support.JpaDaoTest;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class JpaTrainerDaoTest extends JpaDaoTest {

    @Autowired
    private TrainerDao trainerDao;

    @Test
    void saveShouldPersistTrainerTogetherWithItsUser() {
        Trainer trainer = trainer("Maria.Lopez");
        trainer.setSpecialization(trainingType(YOGA));

        Trainer saved = trainerDao.save(trainer);
        flushAndClear();

        assertNotNull(saved.getId());
        assertEquals(YOGA, trainerDao.findByUsername("Maria.Lopez").orElseThrow()
                .getSpecialization().getTrainingTypeName());
    }

    @Test
    void findByUsernameShouldFetchLazySpecialization() {
        persistTrainer("Maria.Lopez", YOGA);
        flushAndClear();

        Trainer found = trainerDao.findByUsername("Maria.Lopez").orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getSpecialization()));
    }

    @Test
    void findByUsernameShouldReturnEmptyWhenUsernameIsUnknown() {
        persistTrainer("Maria.Lopez", YOGA);

        assertTrue(trainerDao.findByUsername("Unknown.User").isEmpty());
    }

    @Test
    void findByUsernamesShouldReturnOnlyMatchingTrainers() {
        persistTrainer("Maria.Lopez", YOGA);
        persistTrainer("Carlos.Diaz", FITNESS);
        persistTrainer("Anna.White", YOGA);

        List<Trainer> found = trainerDao.findByUsernames(Set.of("Maria.Lopez", "Anna.White", "Unknown.User"));

        assertEquals(Set.of("Maria.Lopez", "Anna.White"), usernamesOf(found));
    }

    @Test
    void findByUsernamesShouldReturnEmptyListWhenNoUsernamesAreGiven() {
        persistTrainer("Maria.Lopez", YOGA);

        assertTrue(trainerDao.findByUsernames(Set.of()).isEmpty());
    }

    @Test
    void findActiveNotAssignedToTraineeShouldSkipAssignedAndInactiveTrainers() {
        Trainee trainee = persistTrainee("John.Smith");
        trainee.getTrainers().add(persistTrainer("Maria.Lopez", YOGA));
        persistTrainer("Carlos.Diaz", FITNESS);
        persistTrainer("Anna.White", YOGA).getUser().setActive(false);
        flushAndClear();

        List<Trainer> found = trainerDao.findActiveNotAssignedToTrainee("John.Smith");

        assertEquals(Set.of("Carlos.Diaz"), usernamesOf(found));
    }

    @Test
    void findActiveNotAssignedToTraineeShouldReturnEveryActiveTrainerWhenNoneIsAssigned() {
        persistTrainee("John.Smith");
        persistTrainer("Maria.Lopez", YOGA);
        persistTrainer("Carlos.Diaz", FITNESS);
        flushAndClear();

        assertEquals(2, trainerDao.findActiveNotAssignedToTrainee("John.Smith").size());
    }

    private static Set<String> usernamesOf(List<Trainer> trainers) {
        return Set.copyOf(trainers.stream().map(trainer -> trainer.getUser().getUsername()).toList());
    }

    @Test
    void existsByUsernameShouldBeTrueOnlyForTrainers() {
        persistTrainer("Maria.Lopez", YOGA);
        persistTrainee("John.Smith");

        assertTrue(trainerDao.existsByUsername("Maria.Lopez"));
        assertFalse(trainerDao.existsByUsername("John.Smith"));
    }

    @Test
    void findWithTraineesByUsernameShouldFetchAssignedTrainees() {
        Trainer trainer = persistTrainer("Maria.Lopez", YOGA);
        Trainee trainee = persistTrainee("John.Smith");
        trainee.getTrainers().add(trainer);
        persistTrainee("Jane.Doe");
        flushAndClear();

        Trainer found = trainerDao.findWithTraineesByUsername("Maria.Lopez").orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getTrainees()));
        assertEquals(Set.of("John.Smith"), Set.copyOf(found.getTrainees().stream()
                .map(assigned -> assigned.getUser().getUsername()).toList()));
    }

    @Test
    void findWithTraineesByUsernameShouldReturnEmptyWhenUsernameIsUnknown() {
        assertTrue(trainerDao.findWithTraineesByUsername("Unknown.User").isEmpty());
    }
}
