package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import com.crm.gym.metrics.GymMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    private static final String USERNAME = "John.Smith";

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private GymMetrics gymMetrics;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        traineeService = new TraineeServiceImpl();
        traineeService.setTraineeDao(traineeDao);
        traineeService.setTrainerDao(trainerDao);
        traineeService.setUsernameGenerator(usernameGenerator);
        traineeService.setPasswordGenerator(passwordGenerator);
        traineeService.setPasswordEncoder(passwordEncoder);
        traineeService.setGymMetrics(gymMetrics);
    }

    @Test
    void createShouldAssignCredentialsAndActivateWhenTraineeIsValid() {
        Trainee trainee = trainee("John", "Smith");
        when(usernameGenerator.generate("John", "Smith")).thenReturn("John.Smith1");
        when(passwordGenerator.generate()).thenReturn("aB3dE5fG7h");
        when(traineeDao.save(trainee)).thenReturn(trainee);

        Credentials credentials = traineeService.create(trainee);

        assertEquals("John.Smith1", credentials.username());
        assertEquals("aB3dE5fG7h", credentials.password());
        assertEquals(credentials.username(), trainee.getUser().getUsername());
        assertTrue(passwordEncoder.matches("aB3dE5fG7h", trainee.getUser().getPassword()));
        assertTrue(trainee.getUser().isActive());

        verify(gymMetrics).traineeRegistered();
    }

    @Test
    void createShouldRejectTraineeWhenFirstNameIsBlank() {
        Trainee trainee = trainee(" ", "Smith");

        assertThrows(IllegalArgumentException.class, () -> traineeService.create(trainee));
        verifyNoInteractions(usernameGenerator, passwordGenerator, traineeDao);
    }

    @Test
    void createShouldRejectTraineeWhenUserIsMissing() {
        Trainee trainee = trainee("John", "Smith");
        trainee.setUser(null);

        assertThrows(IllegalArgumentException.class, () -> traineeService.create(trainee));
        verifyNoInteractions(usernameGenerator, passwordGenerator, traineeDao);
    }

    @Test
    void createShouldRejectNullTrainee() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.create(null));
    }

    @Test
    void getProfileShouldReturnTraineeWithTrainers() {
        Trainee trainee = givenTraineeWithTrainers();

        assertSame(trainee, traineeService.getProfile(USERNAME));
    }

    @Test
    void getProfileShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.findWithTrainersByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.getProfile(USERNAME));
    }

    @Test
    void updateShouldApplyChangesAndKeepCredentials() {
        givenTraineeWithTrainers();
        Trainee changes = trainee("Johnny", "Smith");
        changes.setAddress("221B Baker Street");
        changes.setDateOfBirth(LocalDate.of(2000, 1, 1));
        changes.getUser().setActive(false);

        Trainee updated = traineeService.update(USERNAME, changes);

        assertEquals("Johnny", updated.getUser().getFirstName());
        assertEquals("221B Baker Street", updated.getAddress());
        assertEquals(LocalDate.of(2000, 1, 1), updated.getDateOfBirth());
        assertFalse(updated.getUser().isActive());
        assertEquals(USERNAME, updated.getUser().getUsername());
        assertEquals(PASSWORD, updated.getUser().getPassword());
    }

    @Test
    void updateShouldRejectChangesWhenLastNameIsMissing() {
        Trainee changes = trainee("Johnny", null);

        assertThrows(IllegalArgumentException.class, () -> traineeService.update(USERNAME, changes));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void updateShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.findWithTrainersByUsername(USERNAME)).thenReturn(Optional.empty());
        Trainee changes = trainee("Johnny", "Smith");

        assertThrows(EntityNotFoundException.class, () -> traineeService.update(USERNAME, changes));
    }

    @Test
    void deleteShouldRemoveTrainee() {
        Trainee trainee = trainee(USERNAME);
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.of(trainee));

        traineeService.delete(USERNAME);

        verify(traineeDao).delete(trainee);
    }

    @Test
    void deleteShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.delete(USERNAME));
        verify(traineeDao, never()).delete(any());
    }

    @Test
    void getUnassignedTrainersShouldQueryActiveTrainersNotAssignedToTrainee() {
        List<Trainer> trainers = List.of(trainer("Maria.Lopez"));
        when(traineeDao.existsByUsername(USERNAME)).thenReturn(true);
        when(trainerDao.findActiveNotAssignedToTrainee(USERNAME)).thenReturn(trainers);

        assertEquals(trainers, traineeService.getUnassignedTrainers(USERNAME));
    }

    @Test
    void getUnassignedTrainersShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.existsByUsername(USERNAME)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> traineeService.getUnassignedTrainers(USERNAME));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void updateTrainersShouldReplaceAssignedTrainers() {
        Trainee trainee = givenTraineeWithTrainers();
        trainee.getTrainers().add(trainer("Old.Trainer"));
        Trainer maria = trainer("Maria.Lopez");
        when(trainerDao.findByUsernames(Set.of("Maria.Lopez"))).thenReturn(List.of(maria));

        List<Trainer> updated = traineeService.updateTrainers(USERNAME, List.of("Maria.Lopez"));

        assertEquals(List.of(maria), updated);
        assertEquals(Set.of(maria), trainee.getTrainers());
    }

    @Test
    void updateTrainersShouldFailAndKeepTrainersWhenSomeTrainerIsUnknown() {
        Trainee trainee = givenTraineeWithTrainers();
        Trainer current = trainer("Old.Trainer");
        trainee.getTrainers().add(current);
        when(trainerDao.findByUsernames(any())).thenReturn(List.of(trainer("Maria.Lopez")));
        List<String> requested = List.of("Maria.Lopez", "Unknown.Trainer");

        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTrainers(USERNAME, requested));
        assertEquals(Set.of(current), trainee.getTrainers());
    }

    @Test
    void updateTrainersShouldRejectMissingList() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainers(USERNAME, null));
        verifyNoInteractions(traineeDao, trainerDao);
    }

    private Trainee givenTraineeWithTrainers() {
        Trainee trainee = trainee(USERNAME);
        when(traineeDao.findWithTrainersByUsername(USERNAME)).thenReturn(Optional.of(trainee));
        return trainee;
    }
}
