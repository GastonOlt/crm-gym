package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.credentials;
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
class TrainerServiceImplTest {

    private static final Credentials CREDENTIALS = credentials("Maria.Lopez");

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private TrainingTypeDao trainingTypeDao;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        trainerService = new TrainerServiceImpl();
        trainerService.setTrainerDao(trainerDao);
        trainerService.setTrainingTypeDao(trainingTypeDao);
        trainerService.setAuthenticationService(authenticationService);
        trainerService.setUsernameGenerator(usernameGenerator);
        trainerService.setPasswordGenerator(passwordGenerator);
    }

    @Test
    void createShouldResolveSpecializationAndAssignCredentials() {
        Trainer trainer = trainer("Maria", "Lopez", YOGA);
        TrainingType storedYoga = new TrainingType(YOGA);
        when(trainingTypeDao.findByName(YOGA)).thenReturn(Optional.of(storedYoga));
        when(usernameGenerator.generate("Maria", "Lopez")).thenReturn("Maria.Lopez");
        when(passwordGenerator.generate()).thenReturn("Lk9jHg1fDs");
        when(trainerDao.save(trainer)).thenReturn(trainer);

        Trainer created = trainerService.create(trainer);

        assertSame(storedYoga, created.getSpecialization());
        assertEquals("Maria.Lopez", created.getUser().getUsername());
        assertEquals("Lk9jHg1fDs", created.getUser().getPassword());
        assertTrue(created.getUser().isActive());
    }

    @Test
    void createShouldFailWhenSpecializationIsUnknown() {
        Trainer trainer = trainer("Maria", "Lopez", "Pilates");
        when(trainingTypeDao.findByName("Pilates")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.create(trainer));
        verify(trainerDao, never()).save(any());
    }

    @Test
    void createShouldRejectTrainerWhenSpecializationIsMissing() {
        Trainer trainer = trainer("Maria", "Lopez", YOGA);
        trainer.setSpecialization(null);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainingTypeDao, usernameGenerator, passwordGenerator, trainerDao);
    }

    @Test
    void createShouldRejectTrainerWhenLastNameIsBlank() {
        Trainer trainer = trainer("Maria", "", YOGA);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainingTypeDao, usernameGenerator, passwordGenerator, trainerDao);
    }

    @Test
    void getProfileShouldReturnAuthenticatedTrainer() {
        Trainer trainer = trainer("Maria.Lopez");
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);

        assertSame(trainer, trainerService.getProfile(CREDENTIALS));
    }

    @Test
    void changePasswordShouldReplaceStoredPassword() {
        Trainer trainer = trainer("Maria.Lopez");
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);

        trainerService.changePassword(CREDENTIALS, "N3wPassword");

        assertEquals("N3wPassword", trainer.getUser().getPassword());
    }

    @Test
    void changePasswordShouldRejectMissingPassword() {
        Trainer trainer = trainer("Maria.Lopez");
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);

        assertThrows(IllegalArgumentException.class, () -> trainerService.changePassword(CREDENTIALS, null));
        assertEquals(PASSWORD, trainer.getUser().getPassword());
    }

    @Test
    void updateShouldChangeNamesAndKeepUsernameAndSpecialization() {
        Trainer trainer = trainer("Maria.Lopez");
        TrainingType specialization = trainer.getSpecialization();
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);

        Trainer updated = trainerService.update(CREDENTIALS, trainer("Maria Jose", "Perez", "Zumba"));

        assertEquals("Maria Jose", updated.getUser().getFirstName());
        assertEquals("Perez", updated.getUser().getLastName());
        assertEquals("Maria.Lopez", updated.getUser().getUsername());
        assertSame(specialization, updated.getSpecialization());
    }

    @Test
    void updateShouldRejectChangesWhenFirstNameIsBlank() {
        Trainer trainer = trainer("Maria.Lopez");
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);
        Trainer changes = trainer("", "Lopez", YOGA);

        assertThrows(IllegalArgumentException.class, () -> trainerService.update(CREDENTIALS, changes));
        assertEquals("John", trainer.getUser().getFirstName());
    }

    @Test
    void toggleActiveShouldSwitchStateOnEveryCall() {
        Trainer trainer = trainer("Maria.Lopez");
        when(authenticationService.authenticateTrainer(CREDENTIALS)).thenReturn(trainer);

        assertFalse(trainerService.toggleActive(CREDENTIALS));
        assertTrue(trainerService.toggleActive(CREDENTIALS));
        assertTrue(trainer.getUser().isActive());
    }
}
