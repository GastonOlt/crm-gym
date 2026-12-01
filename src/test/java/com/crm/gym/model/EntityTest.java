package com.crm.gym.model;

import com.crm.gym.dto.Credentials;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.credentials;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static com.crm.gym.support.TestEntities.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Test
    void traineesShouldBeEqualOnlyWhenIdsMatch() {
        Trainee trainee = trainee("John.Smith");
        Trainee sameId = trainee("Other.Name");
        trainee.setId(1L);
        sameId.setId(1L);

        assertEquals(trainee, trainee);
        assertEquals(trainee, sameId);
        assertNotEquals(trainee, trainee("John.Smith"));
        assertNotEquals(trainee("John.Smith"), trainee("John.Smith"));
        assertNotEquals(trainee, null);
        assertNotEquals(trainee, trainer("John.Smith"));
    }

    @Test
    void otherEntitiesShouldCompareByIdentifier() {
        User user = user("John.Smith");
        Trainer trainer = trainer("Maria.Lopez");
        Training training = training(YOGA, DATE);
        user.setId(1L);
        trainer.setId(1L);
        training.setId(1L);

        assertEquals(user, user);
        assertNotEquals(user, user("John.Smith"));
        assertNotEquals(user, null);
        assertEquals(trainer, trainer);
        assertNotEquals(trainer, trainer("Maria.Lopez"));
        assertNotEquals(trainer, null);
        assertEquals(training, training);
        assertNotEquals(training, training(YOGA, DATE));
        assertNotEquals(training, null);
        assertNotEquals(new TrainingType(YOGA), new TrainingType(YOGA));
        assertNotEquals(new TrainingType(YOGA), null);
    }

    @Test
    void hashCodeShouldStayStableWhenIdIsAssigned() {
        Trainee trainee = trainee("John", "Smith");
        int hashBeforePersist = trainee.hashCode();

        trainee.setId(10L);

        assertEquals(hashBeforePersist, trainee.hashCode());
        assertEquals(new TrainingType(YOGA).hashCode(), new TrainingType("Zumba").hashCode());
        assertEquals(user("a").hashCode(), user("b").hashCode());
        assertEquals(trainer("a").hashCode(), trainer("b").hashCode());
        assertEquals(training(YOGA, DATE).hashCode(), training("Zumba", DATE).hashCode());
    }

    @Test
    void toStringShouldDescribeEntitiesWithoutExposingPasswords() {
        String description = String.join(" ", trainee("John.Smith").toString(), trainer("Maria.Lopez").toString(),
                training(YOGA, DATE).toString(), credentials("John.Smith").toString());

        assertTrue(description.contains("John.Smith"));
        assertTrue(description.contains("Maria.Lopez"));
        assertTrue(description.contains(YOGA));
        assertFalse(description.contains(PASSWORD));
    }

    @Test
    void credentialsShouldKeepPasswordAccessible() {
        assertEquals(PASSWORD, new Credentials("John.Smith", PASSWORD).password());
    }
}
