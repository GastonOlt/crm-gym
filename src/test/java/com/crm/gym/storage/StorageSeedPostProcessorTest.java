package com.crm.gym.storage;

import com.crm.gym.config.StorageConfig;
import com.crm.gym.exception.StorageInitializationException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static com.crm.gym.support.TestEntities.YOGA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StorageSeedPostProcessorTest {

    private static final String SEED_FILE = "test-seed-data.json";

    private StorageSeedPostProcessor postProcessor;

    @BeforeEach
    void setUp() {
        postProcessor = new StorageSeedPostProcessor(new ClassPathResource(SEED_FILE));
    }

    @Test
    void postProcessShouldSeedTraineeStorageWhenBeanIsTraineeStorage() {
        Map<Long, Trainee> storage = new HashMap<>();

        Object processed = postProcessor.postProcessAfterInitialization(storage, StorageConfig.TRAINEE_STORAGE);

        assertSame(storage, processed);
        Trainee trainee = storage.get(1L);
        assertEquals("John.Smith", trainee.getUsername());
        assertEquals(LocalDate.of(1990, 5, 10), trainee.getDateOfBirth());
        assertTrue(trainee.isActive());
    }

    @Test
    void postProcessShouldSeedTrainerStorageWhenBeanIsTrainerStorage() {
        Map<Long, Trainer> storage = new HashMap<>();

        postProcessor.postProcessAfterInitialization(storage, StorageConfig.TRAINER_STORAGE);

        assertEquals(YOGA, storage.get(1L).getSpecialization());
    }

    @Test
    void postProcessShouldSeedTrainingStorageWhenBeanIsTrainingStorage() {
        Map<Long, Training> storage = new HashMap<>();

        postProcessor.postProcessAfterInitialization(storage, StorageConfig.TRAINING_STORAGE);

        assertEquals(60, storage.get(1L).getTrainingDuration());
    }

    @Test
    void postProcessShouldLeaveBeanUntouchedWhenBeanIsNotAStorage() {
        Map<Long, Trainee> unrelatedMap = new HashMap<>();

        Object processed = postProcessor.postProcessAfterInitialization(unrelatedMap, "unrelatedBean");

        assertSame(unrelatedMap, processed);
        assertTrue(unrelatedMap.isEmpty());
    }

    @Test
    void seedFileShouldBeReadOnceOnCreationAndReusedForEveryStorage() throws IOException {
        Resource seedFile = spy(new ClassPathResource(SEED_FILE));

        StorageSeedPostProcessor processor = new StorageSeedPostProcessor(seedFile);
        verify(seedFile, times(1)).getInputStream();

        processor.postProcessAfterInitialization(new HashMap<Long, Trainee>(), StorageConfig.TRAINEE_STORAGE);
        processor.postProcessAfterInitialization(new HashMap<Long, Trainer>(), StorageConfig.TRAINER_STORAGE);
        processor.postProcessAfterInitialization(new HashMap<Long, Training>(), StorageConfig.TRAINING_STORAGE);

        verify(seedFile, times(1)).getInputStream();
    }

    @Test
    void postProcessShouldLeaveStorageEmptyWhenSeedFileDoesNotExist() {
        StorageSeedPostProcessor processor =
                new StorageSeedPostProcessor(new ClassPathResource("missing-seed-data.json"));
        Map<Long, Trainee> storage = new HashMap<>();

        processor.postProcessAfterInitialization(storage, StorageConfig.TRAINEE_STORAGE);

        assertTrue(storage.isEmpty());
    }

    @Test
    void postProcessShouldLeaveStorageEmptyWhenNamespaceIsMissingFromFile() {
        StorageSeedPostProcessor processor = new StorageSeedPostProcessor(jsonResource("{\"trainees\": []}"));
        Map<Long, Trainer> storage = new HashMap<>();

        processor.postProcessAfterInitialization(storage, StorageConfig.TRAINER_STORAGE);

        assertTrue(storage.isEmpty());
    }

    @Test
    void postProcessShouldFailWhenSeedFileHasDuplicateIds() {
        StorageSeedPostProcessor processor = new StorageSeedPostProcessor(jsonResource(
                "{\"trainees\": [{\"userId\": 1, \"firstName\": \"John\"}, {\"userId\": 1, \"firstName\": \"Jane\"}]}"));
        Map<Long, Trainee> storage = new HashMap<>();

        assertThrows(IllegalStateException.class,
                () -> processor.postProcessAfterInitialization(storage, StorageConfig.TRAINEE_STORAGE));
    }

    @Test
    void creationShouldFailWhenSeedFileIsMalformed() {
        Resource malformedFile = jsonResource("{ \"trainees\": [ {");

        assertThrows(StorageInitializationException.class, () -> new StorageSeedPostProcessor(malformedFile));
    }

    @Test
    void creationShouldFailWhenSeedFileCannotBeRead() throws IOException {
        Resource unreadableFile = mock(Resource.class);
        when(unreadableFile.exists()).thenReturn(true);
        when(unreadableFile.getInputStream()).thenThrow(new IOException("disk error"));

        assertThrows(StorageInitializationException.class, () -> new StorageSeedPostProcessor(unreadableFile));
    }

    private static Resource jsonResource(String json) {
        return new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8));
    }
}
