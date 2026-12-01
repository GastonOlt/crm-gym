package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.credentials;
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

    private static final Credentials CREDENTIALS = credentials("John.Smith");

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        traineeService = new TraineeServiceImpl();
        traineeService.setTraineeDao(traineeDao);
        traineeService.setTrainerDao(trainerDao);
        traineeService.setAuthenticationService(authenticationService);
        traineeService.setUsernameGenerator(usernameGenerator);
        traineeService.setPasswordGenerator(passwordGenerator);
    }

    @Test
    void createShouldAssignCredentialsAndActivateWhenTraineeIsValid() {
        Trainee trainee = trainee("John", "Smith");
        when(usernameGenerator.generate("John", "Smith")).thenReturn("John.Smith1");
        when(passwordGenerator.generate()).thenReturn("aB3dE5fG7h");
        when(traineeDao.save(trainee)).thenReturn(trainee);

        Trainee created = traineeService.create(trainee);

        assertEquals("John.Smith1", created.getUser().getUsername());
        assertEquals("aB3dE5fG7h", created.getUser().getPassword());
        assertTrue(created.getUser().isActive());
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
    void getProfileShouldReturnAuthenticatedTraineeWithTrainers() {
        Trainee trainee = trainee("John.Smith");
        givenAuthenticatedWithTrainers(trainee);

        assertSame(trainee, traineeService.getProfile(CREDENTIALS));
    }

    @Test
    void getProfileShouldFailWhenTraineeDisappearsAfterAuthentication() {
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee("John.Smith"));
        when(traineeDao.findWithTrainersByUsername("John.Smith")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.getProfile(CREDENTIALS));
    }

    @Test
    void changePasswordShouldReplaceStoredPassword() {
        Trainee trainee = trainee("John.Smith");
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        traineeService.changePassword(CREDENTIALS, "N3wPassword");

        assertEquals("N3wPassword", trainee.getUser().getPassword());
    }

    @Test
    void changePasswordShouldKeepPasswordWhenNewOneIsBlank() {
        Trainee trainee = trainee("John.Smith");
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        assertThrows(IllegalArgumentException.class, () -> traineeService.changePassword(CREDENTIALS, " "));
        assertEquals(PASSWORD, trainee.getUser().getPassword());
    }

    @Test
    void updateShouldApplyChangesAndKeepCredentials() {
        Trainee trainee = trainee("John.Smith");
        Trainee changes = trainee("Johnny", "Smith");
        changes.setAddress("221B Baker Street");
        changes.setDateOfBirth(LocalDate.of(2000, 1, 1));
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        Trainee updated = traineeService.update(CREDENTIALS, changes);

        assertEquals("Johnny", updated.getUser().getFirstName());
        assertEquals("221B Baker Street", updated.getAddress());
        assertEquals(LocalDate.of(2000, 1, 1), updated.getDateOfBirth());
        assertEquals("John.Smith", updated.getUser().getUsername());
        assertEquals(PASSWORD, updated.getUser().getPassword());
    }

    @Test
    void updateShouldRejectChangesWhenLastNameIsMissing() {
        Trainee trainee = trainee("John.Smith");
        Trainee changes = trainee("Johnny", null);
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        assertThrows(IllegalArgumentException.class, () -> traineeService.update(CREDENTIALS, changes));
        assertEquals("John", trainee.getUser().getFirstName());
    }

    @Test
    void toggleActiveShouldSwitchStateOnEveryCall() {
        Trainee trainee = trainee("John.Smith");
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        assertFalse(traineeService.toggleActive(CREDENTIALS));
        assertTrue(traineeService.toggleActive(CREDENTIALS));
        assertTrue(trainee.getUser().isActive());
    }

    @Test
    void deleteShouldRemoveAuthenticatedTrainee() {
        Trainee trainee = trainee("John.Smith");
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);

        traineeService.delete(CREDENTIALS);

        verify(traineeDao).delete(trainee);
    }

    @Test
    void deleteShouldNotTouchStorageWhenAuthenticationFails() {
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenThrow(new AuthenticationException());

        assertThrows(AuthenticationException.class, () -> traineeService.delete(CREDENTIALS));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void getUnassignedTrainersShouldQueryByAuthenticatedUsername() {
        List<Trainer> trainers = List.of(trainer("Maria.Lopez"));
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee("John.Smith"));
        when(trainerDao.findActiveNotAssignedToTrainee("John.Smith")).thenReturn(trainers);

        assertEquals(trainers, traineeService.getUnassignedTrainers(CREDENTIALS));
    }

    @Test
    void updateTrainersShouldReplaceAssignedTrainers() {
        Trainee trainee = trainee("John.Smith");
        trainee.getTrainers().add(trainer("Old.Trainer"));
        Trainer maria = trainer("Maria.Lopez");
        givenAuthenticatedWithTrainers(trainee);
        when(trainerDao.findByUsernames(Set.of("Maria.Lopez"))).thenReturn(List.of(maria));

        List<Trainer> updated = traineeService.updateTrainers(CREDENTIALS, List.of("Maria.Lopez"));

        assertEquals(List.of(maria), updated);
        assertEquals(Set.of(maria), trainee.getTrainers());
    }

    @Test
    void updateTrainersShouldFailAndKeepTrainersWhenSomeTrainerIsUnknown() {
        Trainee trainee = trainee("John.Smith");
        Trainer current = trainer("Old.Trainer");
        trainee.getTrainers().add(current);
        givenAuthenticatedWithTrainers(trainee);
        when(trainerDao.findByUsernames(any())).thenReturn(List.of(trainer("Maria.Lopez")));
        List<String> requested = List.of("Maria.Lopez", "Unknown.Trainer");

        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTrainers(CREDENTIALS, requested));
        assertEquals(Set.of(current), trainee.getTrainers());
    }

    @Test
    void updateTrainersShouldRejectMissingList() {
        givenAuthenticatedWithTrainers(trainee("John.Smith"));

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainers(CREDENTIALS, null));
        verify(trainerDao, never()).findByUsernames(any());
    }

    private void givenAuthenticatedWithTrainers(Trainee trainee) {
        when(authenticationService.authenticateTrainee(CREDENTIALS)).thenReturn(trainee);
        when(traineeDao.findWithTrainersByUsername(trainee.getUser().getUsername())).thenReturn(Optional.of(trainee));
    }
}
