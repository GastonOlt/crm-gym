package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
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

import java.util.Optional;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.trainingType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    private static final String USERNAME = "Maria.Lopez";
    private static final TrainingType YOGA_TYPE = trainingType(2L, YOGA);

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private TrainingTypeDao trainingTypeDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private GymMetrics gymMetrics;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        trainerService = new TrainerServiceImpl();
        trainerService.setTrainerDao(trainerDao);
        trainerService.setTrainingTypeDao(trainingTypeDao);
        trainerService.setUsernameGenerator(usernameGenerator);
        trainerService.setPasswordGenerator(passwordGenerator);
        trainerService.setPasswordEncoder(passwordEncoder);
        trainerService.setGymMetrics(gymMetrics);
    }

    @Test
    void createShouldResolveSpecializationAndAssignCredentials() {
        Trainer trainer = newTrainer(2L);
        when(trainingTypeDao.findById(2L)).thenReturn(Optional.of(YOGA_TYPE));
        when(usernameGenerator.generate("Maria", "Lopez")).thenReturn(USERNAME);
        when(passwordGenerator.generate()).thenReturn("aB3dE5fG7h");
        when(trainerDao.save(trainer)).thenReturn(trainer);

        Credentials credentials = trainerService.create(trainer);

        assertSame(YOGA_TYPE, trainer.getSpecialization());
        assertEquals(USERNAME, credentials.username());
        assertEquals("aB3dE5fG7h", credentials.password());
        assertEquals(credentials.username(), trainer.getUser().getUsername());
        assertTrue(passwordEncoder.matches("aB3dE5fG7h", trainer.getUser().getPassword()));
        assertTrue(trainer.getUser().isActive());

        verify(gymMetrics).trainerRegistered();
    }

    @Test
    void createShouldFailWhenSpecializationIsUnknown() {
        Trainer trainer = newTrainer(99L);
        when(trainingTypeDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainerDao, usernameGenerator, passwordGenerator);
    }

    @Test
    void createShouldRejectTrainerWithoutSpecialization() {
        Trainer trainer = newTrainer(2L);
        trainer.setSpecialization(null);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainingTypeDao, trainerDao);
    }

    @Test
    void createShouldRejectSpecializationWithoutId() {
        Trainer trainer = newTrainer(null);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainingTypeDao, trainerDao);
    }

    @Test
    void createShouldRejectTrainerWhenLastNameIsBlank() {
        Trainer trainer = trainer("Maria", " ", YOGA);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(trainingTypeDao, trainerDao);
    }

    @Test
    void createShouldRejectNullTrainer() {
        assertThrows(IllegalArgumentException.class, () -> trainerService.create(null));
    }

    @Test
    void getProfileShouldReturnTrainerWithTrainees() {
        Trainer trainer = givenTrainerWithTrainees();

        assertSame(trainer, trainerService.getProfile(USERNAME));
    }

    @Test
    void getProfileShouldFailWhenTrainerDoesNotExist() {
        when(trainerDao.findWithTraineesByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.getProfile(USERNAME));
    }

    @Test
    void updateShouldApplyNamesAndStatusAndKeepCredentialsAndSpecialization() {
        givenTrainerWithTrainees();
        Trainer changes = newTrainer(null);
        changes.getUser().setFirstName("Maria Jose");
        changes.getUser().setActive(false);

        Trainer updated = trainerService.update(USERNAME, changes);

        assertEquals("Maria Jose", updated.getUser().getFirstName());
        assertFalse(updated.getUser().isActive());
        assertSame(YOGA_TYPE, updated.getSpecialization());
        assertEquals(USERNAME, updated.getUser().getUsername());
        assertEquals(PASSWORD, updated.getUser().getPassword());
    }

    @Test
    void updateShouldAcceptTheCurrentSpecialization() {
        givenTrainerWithTrainees();

        Trainer updated = trainerService.update(USERNAME, newTrainer(2L));

        assertSame(YOGA_TYPE, updated.getSpecialization());
    }

    @Test
    void updateShouldRejectSpecializationChange() {
        Trainer trainer = givenTrainerWithTrainees();
        Trainer changes = newTrainer(1L);
        changes.getUser().setFirstName("Other");

        assertThrows(IllegalArgumentException.class, () -> trainerService.update(USERNAME, changes));
        assertEquals("John", trainer.getUser().getFirstName());
    }

    @Test
    void updateShouldRejectChangesWithoutUser() {
        Trainer changes = newTrainer(null);
        changes.setUser(null);

        assertThrows(IllegalArgumentException.class, () -> trainerService.update(USERNAME, changes));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void updateShouldFailWhenTrainerDoesNotExist() {
        when(trainerDao.findWithTraineesByUsername(USERNAME)).thenReturn(Optional.empty());
        Trainer changes = newTrainer(null);

        assertThrows(EntityNotFoundException.class, () -> trainerService.update(USERNAME, changes));
    }

    private Trainer givenTrainerWithTrainees() {
        Trainer trainer = trainer(USERNAME);
        trainer.setSpecialization(YOGA_TYPE);
        when(trainerDao.findWithTraineesByUsername(USERNAME)).thenReturn(Optional.of(trainer));
        return trainer;
    }

    private static Trainer newTrainer(Long specializationId) {
        Trainer trainer = trainer("Maria", "Lopez", YOGA);
        trainer.setSpecialization(TrainingType.reference(specializationId));
        return trainer;
    }
}
