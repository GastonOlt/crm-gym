package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.crm.gym.support.TestEntities.STORED_PASSWORD;
import static com.crm.gym.support.TestEntities.trainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        trainerService = new TrainerServiceImpl();
        trainerService.setTrainerDao(trainerDao);
        trainerService.setUsernameGenerator(usernameGenerator);
        trainerService.setPasswordGenerator(passwordGenerator);
    }

    @Test
    void createShouldAssignCredentialsAndActivateWhenTrainerIsValid() {
        Trainer trainer = trainer("Maria", "Lopez");
        when(usernameGenerator.generate("Maria", "Lopez")).thenReturn("Maria.Lopez");
        when(passwordGenerator.generate()).thenReturn("Lk9jHg1fDs");
        when(trainerDao.save(trainer)).thenReturn(trainer);

        Trainer created = trainerService.create(trainer);

        assertEquals("Maria.Lopez", created.getUsername());
        assertEquals("Lk9jHg1fDs", created.getPassword());
        assertTrue(created.isActive());
    }

    @Test
    void createShouldRejectTrainerWhenSpecializationIsMissing() {
        Trainer trainer = trainer("Maria", "Lopez");
        trainer.setSpecialization(null);

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(usernameGenerator, passwordGenerator, trainerDao);
    }

    @Test
    void createShouldRejectTrainerWhenLastNameIsBlank() {
        Trainer trainer = trainer("Maria", "");

        assertThrows(IllegalArgumentException.class, () -> trainerService.create(trainer));
        verifyNoInteractions(usernameGenerator, passwordGenerator, trainerDao);
    }

    @Test
    void updateShouldKeepStoredCredentialsWhenTrainerExists() {
        Trainer stored = trainer(1L, "Maria.Lopez");
        Trainer changes = trainer("Maria", "Lopez");
        changes.setUserId(1L);
        changes.setSpecialization(new TrainingType("Pilates"));
        changes.setPassword("tampered");
        when(trainerDao.findById(1L)).thenReturn(Optional.of(stored));
        when(trainerDao.update(changes)).thenReturn(changes);

        Trainer updated = trainerService.update(changes);

        assertEquals(new TrainingType("Pilates"), updated.getSpecialization());
        assertEquals("Maria.Lopez", updated.getUsername());
        assertEquals(STORED_PASSWORD, updated.getPassword());
    }

    @Test
    void updateShouldFailWhenTrainerDoesNotExist() {
        Trainer changes = trainer("Maria", "Lopez");
        changes.setUserId(99L);
        when(trainerDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.update(changes));
        verify(trainerDao, never()).update(any());
    }

    @Test
    void selectByIdShouldReturnTrainerProvidedByDao() {
        Trainer stored = trainer(1L, "Maria.Lopez");
        when(trainerDao.findById(1L)).thenReturn(Optional.of(stored));

        assertEquals(Optional.of(stored), trainerService.selectById(1L));
    }

    @Test
    void selectAllShouldReturnEveryTrainerProvidedByDao() {
        List<Trainer> stored = List.of(trainer(1L, "Maria.Lopez"));
        when(trainerDao.findAll()).thenReturn(stored);

        assertEquals(stored, trainerService.selectAll());
    }
}
