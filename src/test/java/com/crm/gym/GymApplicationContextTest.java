package com.crm.gym;

import com.crm.gym.config.AppConfig;
import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.facade.GymFacade;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.User;
import com.crm.gym.service.credentials.PasswordGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.LocalDate;
import java.util.List;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainee;
import static com.crm.gym.support.TestEntities.trainer;
import static com.crm.gym.support.TestEntities.training;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = "db.url=jdbc:h2:mem:gym-facade;DB_CLOSE_DELAY=-1")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GymApplicationContextTest {

    private static final TraineeTrainingCriteria ANY_TRAINEE_TRAINING =
            new TraineeTrainingCriteria(null, null, null, null);
    private static final TrainerTrainingCriteria ANY_TRAINER_TRAINING = new TrainerTrainingCriteria(null, null, null);

    @Autowired
    private GymFacade gym;

    private Credentials trainee;
    private Credentials yogaTrainer;
    private Credentials fitnessTrainer;

    @BeforeEach
    void setUp() {
        yogaTrainer = credentialsOf(gym.createTrainer(trainer("Maria", "Lopez", YOGA)).getUser());
        fitnessTrainer = credentialsOf(gym.createTrainer(trainer("Carlos", "Diaz", FITNESS)).getUser());
        trainee = credentialsOf(gym.createTrainee(trainee("John", "Smith")).getUser());
    }

    @Test
    void createShouldGenerateCredentialsAndAvoidUsernamesTakenByOtherProfiles() {
        User sameNames = gym.createTrainer(trainer("John", "Smith", YOGA)).getUser();

        assertEquals("John.Smith", trainee.username());
        assertEquals(PasswordGenerator.PASSWORD_LENGTH, trainee.password().length());
        assertEquals("John.Smith1", sameNames.getUsername());
        assertTrue(gym.authenticateTrainer(yogaTrainer).getUser().isActive());
    }

    @Test
    void changePasswordShouldBeCommittedAndInvalidateOldPassword() {
        gym.changeTraineePassword(trainee, "N3wPassword");

        assertThrows(AuthenticationException.class, () -> gym.getTraineeProfile(trainee));
        assertEquals("John", gym.getTraineeProfile(new Credentials(trainee.username(), "N3wPassword"))
                .getUser().getFirstName());
    }

    @Test
    void updatesAndTogglesShouldBeCommitted() {
        gym.updateTrainee(trainee, trainee("Johnny", "Smith"));
        gym.updateTrainer(yogaTrainer, trainer("Maria Jose", "Lopez", YOGA));

        assertFalse(gym.toggleTraineeActive(trainee));
        assertFalse(gym.toggleTrainerActive(yogaTrainer));
        assertTrue(gym.toggleTrainerActive(yogaTrainer));
        assertEquals("Johnny", gym.getTraineeProfile(trainee).getUser().getFirstName());
        assertFalse(gym.getTraineeProfile(trainee).getUser().isActive());
        assertEquals("Maria Jose", gym.getTrainerProfile(yogaTrainer).getUser().getFirstName());
        assertEquals(YOGA, gym.getTrainerProfile(yogaTrainer).getSpecialization().getTrainingTypeName());
    }

    @Test
    void trainersListShouldBeUpdatedAndReflectedInUnassignedTrainers() {
        assertEquals(2, gym.getUnassignedTrainers(trainee).size());

        gym.updateTraineeTrainers(trainee, List.of(yogaTrainer.username()));

        assertEquals(List.of(fitnessTrainer.username()), usernamesOf(gym.getUnassignedTrainers(trainee)));
        assertEquals(List.of(YOGA), gym.getTraineeProfile(trainee).getTrainers().stream()
                .map(trainer -> trainer.getSpecialization().getTrainingTypeName()).toList());
    }

    @Test
    void addTrainingShouldAssignTrainerAndBeFoundByBothProfiles() {
        gym.addTraining(trainee, fitnessTrainer.username(), training(FITNESS, LocalDate.of(2026, 2, 1)));

        assertEquals(1, gym.getTraineeTrainings(trainee, ANY_TRAINEE_TRAINING).size());
        assertEquals(1, gym.getTrainerTrainings(fitnessTrainer, ANY_TRAINER_TRAINING).size());
        assertEquals(List.of(yogaTrainer.username()), usernamesOf(gym.getUnassignedTrainers(trainee)));
    }

    @Test
    void deleteTraineeShouldRemoveProfileAndItsTrainings() {
        gym.addTraining(trainee, yogaTrainer.username(), training(YOGA, LocalDate.of(2026, 2, 1)));

        gym.deleteTrainee(trainee);

        assertThrows(AuthenticationException.class, () -> gym.authenticateTrainee(trainee));
        assertTrue(gym.getTrainerTrainings(yogaTrainer, ANY_TRAINER_TRAINING).isEmpty());
    }

    private static Credentials credentialsOf(User user) {
        return new Credentials(user.getUsername(), user.getPassword());
    }

    private static List<String> usernamesOf(List<Trainer> trainers) {
        return trainers.stream().map(trainer -> trainer.getUser().getUsername()).toList();
    }
}
