package com.crm.gym.service.credentials;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    private static final String BASE_USERNAME = "John.Smith";

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    private UsernameGenerator usernameGenerator;

    @BeforeEach
    void setUp() {
        usernameGenerator = new UsernameGenerator();
        usernameGenerator.setTraineeDao(traineeDao);
        usernameGenerator.setTrainerDao(trainerDao);
    }

    @Test
    void generateShouldJoinNamesWithDotWhenNobodyHasThem() {
        givenTakenUsernames(List.of("Jane.Doe"), List.of("Maria.Lopez"));

        assertEquals(BASE_USERNAME, usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldAppendSerialWhenTraineeHasSameNames() {
        givenTakenUsernames(List.of(BASE_USERNAME), List.of());

        assertEquals("John.Smith1", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldAppendSerialWhenTrainerHasSameNames() {
        givenTakenUsernames(List.of(), List.of(BASE_USERNAME));

        assertEquals("John.Smith1", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldUseNextSerialWhenSeveralUsersHaveSameNames() {
        givenTakenUsernames(List.of(BASE_USERNAME, "John.Smith1"), List.of("John.Smith2"));

        assertEquals("John.Smith3", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldReuseFirstFreeSerialWhenThereIsAGap() {
        givenTakenUsernames(List.of(BASE_USERNAME, "John.Smith2"), List.of());

        assertEquals("John.Smith1", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldIgnoreLongerNamesSharingThePrefix() {
        givenTakenUsernames(List.of("John.Smithson"), List.of());

        assertEquals(BASE_USERNAME, usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldTrimNamesWhenTheyHaveSurroundingSpaces() {
        givenTakenUsernames(List.of(), List.of());

        assertEquals(BASE_USERNAME, usernameGenerator.generate("  John ", " Smith  "));
    }

    private void givenTakenUsernames(List<String> takenByTrainees, List<String> takenByTrainers) {
        when(traineeDao.findAll()).thenReturn(takenByTrainees.stream().map(username -> trainee(1L, username)).toList());
        when(trainerDao.findAll()).thenReturn(takenByTrainers.stream().map(username -> trainer(1L, username)).toList());
    }
}
