package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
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
import static com.crm.gym.support.TestEntities.trainee;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        traineeService = new TraineeServiceImpl();
        traineeService.setTraineeDao(traineeDao);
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

        assertEquals("John.Smith1", created.getUsername());
        assertEquals("aB3dE5fG7h", created.getPassword());
        assertTrue(created.isActive());
    }

    @Test
    void createShouldRejectTraineeWhenFirstNameIsBlank() {
        Trainee trainee = trainee(" ", "Smith");

        assertThrows(IllegalArgumentException.class, () -> traineeService.create(trainee));
        verifyNoInteractions(usernameGenerator, passwordGenerator, traineeDao);
    }

    @Test
    void createShouldRejectTraineeWhenLastNameIsMissing() {
        Trainee trainee = trainee("John", null);

        assertThrows(IllegalArgumentException.class, () -> traineeService.create(trainee));
        verifyNoInteractions(usernameGenerator, passwordGenerator, traineeDao);
    }

    @Test
    void createShouldRejectNullTrainee() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.create(null));
    }

    @Test
    void updateShouldKeepStoredCredentialsWhenTraineeExists() {
        Trainee stored = trainee(1L, "John.Smith");
        Trainee changes = trainee("Johnny", "Smith");
        changes.setUserId(1L);
        changes.setUsername("Tampered.Username");
        changes.setPassword("tampered");
        when(traineeDao.findById(1L)).thenReturn(Optional.of(stored));
        when(traineeDao.update(changes)).thenReturn(changes);

        Trainee updated = traineeService.update(changes);

        assertEquals("Johnny", updated.getFirstName());
        assertEquals("John.Smith", updated.getUsername());
        assertEquals(STORED_PASSWORD, updated.getPassword());
    }

    @Test
    void updateShouldFailWhenTraineeDoesNotExist() {
        Trainee changes = trainee("John", "Smith");
        changes.setUserId(99L);
        when(traineeDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.update(changes));
        verify(traineeDao, never()).update(any());
    }

    @Test
    void deleteShouldRemoveTraineeWhenItExists() {
        when(traineeDao.deleteById(1L)).thenReturn(true);

        traineeService.delete(1L);

        verify(traineeDao).deleteById(1L);
    }

    @Test
    void deleteShouldFailWhenTraineeDoesNotExist() {
        when(traineeDao.deleteById(99L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> traineeService.delete(99L));
    }

    @Test
    void selectByIdShouldReturnTraineeProvidedByDao() {
        Trainee stored = trainee(1L, "John.Smith");
        when(traineeDao.findById(1L)).thenReturn(Optional.of(stored));

        assertEquals(Optional.of(stored), traineeService.selectById(1L));
    }

    @Test
    void selectAllShouldReturnEveryTraineeProvidedByDao() {
        List<Trainee> stored = List.of(trainee(1L, "John.Smith"), trainee(2L, "Jane.Doe"));
        when(traineeDao.findAll()).thenReturn(stored);

        assertEquals(stored, traineeService.selectAll());
    }
}
