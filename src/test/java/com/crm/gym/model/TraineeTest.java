package com.crm.gym.model;

import org.junit.jupiter.api.Test;

import static com.crm.gym.support.TestEntities.STORED_PASSWORD;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeTest {

    @Test
    void equalsShouldBeTrueWhenComparedWithItself() {
        Trainee trainee = trainee(1L, "John.Smith");

        assertEquals(trainee, trainee);
    }

    @Test
    void equalsShouldBeTrueWhenIdsMatch() {
        assertEquals(trainee(1L, "John.Smith"), trainee(1L, "Other.Name"));
    }

    @Test
    void equalsShouldBeFalseWhenIdsDiffer() {
        assertNotEquals(trainee(1L, "John.Smith"), trainee(2L, "John.Smith"));
    }

    @Test
    void equalsShouldBeFalseWhenIdIsNotAssigned() {
        assertNotEquals(trainee("John", "Smith"), trainee("John", "Smith"));
    }

    @Test
    void equalsShouldBeFalseWhenComparedWithNullOrOtherType() {
        Trainee trainee = trainee(1L, "John.Smith");

        assertNotEquals(trainee, null);
        assertNotEquals(trainee, trainer(1L, "John.Smith"));
    }

    @Test
    void hashCodeShouldStayStableWhenIdIsAssigned() {
        Trainee trainee = trainee("John", "Smith");
        int hashBeforeSave = trainee.hashCode();

        trainee.setUserId(10L);

        assertEquals(hashBeforeSave, trainee.hashCode());
    }

    @Test
    void toStringShouldIncludeUsernameAndHidePassword() {
        String description = trainee(1L, "John.Smith").toString();

        assertTrue(description.contains("John.Smith"));
        assertFalse(description.contains(STORED_PASSWORD));
    }
}
