package com.crm.gym.dao.impl;

import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static com.crm.gym.support.TestEntities.trainee;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTraineeDaoTest {

    private static final Long SEEDED_ID = 7L;

    private Map<Long, Trainee> storage;
    private InMemoryTraineeDao traineeDao;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        storage.put(SEEDED_ID, trainee(SEEDED_ID, "John.Smith"));
        traineeDao = new InMemoryTraineeDao();
        traineeDao.setStorage(storage);
    }

    @Test
    void saveShouldContinueAfterHighestSeededIdWhenStorageHasRecords() {
        Trainee saved = traineeDao.save(trainee("Jane", "Doe"));

        assertEquals(8L, saved.getUserId());
        assertSame(saved, storage.get(8L));
    }

    @Test
    void saveShouldAssignSequentialIdsWhenCalledRepeatedly() {
        Long firstId = traineeDao.save(trainee("Jane", "Doe")).getUserId();
        Long secondId = traineeDao.save(trainee("Mark", "Twain")).getUserId();

        assertEquals(firstId + 1, secondId);
    }

    @Test
    void findByIdShouldReturnTraineeWhenIdExists() {
        assertEquals(Optional.of(storage.get(SEEDED_ID)), traineeDao.findById(SEEDED_ID));
    }

    @Test
    void findByIdShouldReturnEmptyWhenIdIsUnknownOrNull() {
        assertTrue(traineeDao.findById(99L).isEmpty());
        assertTrue(traineeDao.findById(null).isEmpty());
    }

    @Test
    void findAllShouldReturnImmutableSnapshotOfStorage() {
        List<Trainee> trainees = traineeDao.findAll();

        assertEquals(1, trainees.size());
        assertThrows(UnsupportedOperationException.class, () -> trainees.add(trainee("Jane", "Doe")));
    }

    @Test
    void updateShouldReplaceStoredTraineeWhenIdExists() {
        Trainee changes = trainee(SEEDED_ID, "John.Smith");
        changes.setAddress("New Address 1");

        traineeDao.update(changes);

        assertSame(changes, storage.get(SEEDED_ID));
    }

    @Test
    void updateShouldFailWhenIdIsUnknown() {
        Trainee unknown = trainee(99L, "Ghost.User");

        assertThrows(EntityNotFoundException.class, () -> traineeDao.update(unknown));
        assertFalse(storage.containsKey(99L));
    }

    @Test
    void updateShouldFailWhenIdIsMissing() {
        Trainee withoutId = trainee("Jane", "Doe");

        assertThrows(EntityNotFoundException.class, () -> traineeDao.update(withoutId));
    }

    @Test
    void deleteByIdShouldRemoveTraineeWhenIdExists() {
        assertTrue(traineeDao.deleteById(SEEDED_ID));
        assertFalse(storage.containsKey(SEEDED_ID));
    }

    @Test
    void deleteByIdShouldReturnFalseWhenIdIsUnknownOrNull() {
        assertFalse(traineeDao.deleteById(99L));
        assertFalse(traineeDao.deleteById(null));
        assertEquals(1, storage.size());
    }
}
