package com.crm.gym;

import com.crm.gym.config.AppConfig;
import com.crm.gym.config.StorageConfig;
import com.crm.gym.facade.GymFacade;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.service.credentials.PasswordGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Map;

import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = "storage.seed-file=classpath:test-seed-data.json")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GymApplicationContextTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private GymFacade gymFacade;

    @Test
    void contextShouldExposeEveryStorageAsSeparateMapBean() {
        assertInstanceOf(Map.class, applicationContext.getBean(StorageConfig.TRAINEE_STORAGE));
        assertInstanceOf(Map.class, applicationContext.getBean(StorageConfig.TRAINER_STORAGE));
        assertInstanceOf(Map.class, applicationContext.getBean(StorageConfig.TRAINING_STORAGE));
    }

    @Test
    void contextShouldSeedEveryStorageFromConfiguredFile() {
        assertEquals(1, gymFacade.selectAllTrainees().size());
        assertEquals(1, gymFacade.selectAllTrainers().size());
        assertEquals(1, gymFacade.selectAllTrainings().size());
    }

    @Test
    void createTraineeShouldAppendSerialWhenSeededTraineeHasSameNames() {
        Trainee created = gymFacade.createTrainee(trainee("John", "Smith"));

        assertEquals("John.Smith1", created.getUsername());
        assertEquals(2L, created.getUserId());
        assertEquals(PasswordGenerator.PASSWORD_LENGTH, created.getPassword().length());
    }

    @Test
    void createTrainerShouldAvoidUsernamesAlreadyTakenByTrainees() {
        Trainer created = gymFacade.createTrainer(trainer("John", "Smith"));

        assertEquals("John.Smith1", created.getUsername());
    }

    @Test
    void createTrainingShouldReferenceSeededTraineeAndTrainer() {
        Training created = gymFacade.createTraining(training(1L, 1L));

        assertEquals(2L, created.getTrainingId());
        assertEquals(2, gymFacade.selectAllTrainings().size());
    }
}
