package com.crm.gym;

import com.crm.gym.config.AppConfig;
import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.facade.GymFacade;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            runDemo(context.getBean(GymFacade.class));
        } catch (RuntimeException e) {
            log.error("Gym CRM application terminated unexpectedly", e);
        }
    }

    private static void runDemo(GymFacade gym) {
        Credentials yogaTrainer = credentialsOf(gym.createTrainer(newTrainer("Maria", "Lopez", "Yoga")).getUser());
        Credentials fitnessTrainer = credentialsOf(gym.createTrainer(newTrainer("Carlos", "Diaz", "Fitness")).getUser());
        Credentials trainee = credentialsOf(gym.createTrainee(newTrainee("John", "Smith")).getUser());

        gym.authenticateTrainee(trainee);
        gym.authenticateTrainer(yogaTrainer);

        gym.updateTrainee(trainee, newTrainee("Johnny", "Smith"));
        gym.changeTraineePassword(trainee, "N3wPassword");
        trainee = new Credentials(trainee.username(), "N3wPassword");
        log.info("Trainee profile: {}", gym.getTraineeProfile(trainee));

        log.info("Unassigned trainers before update: {}", usernamesOf(gym.getUnassignedTrainers(trainee)));
        gym.updateTraineeTrainers(trainee, List.of(yogaTrainer.username()));
        log.info("Unassigned trainers after update: {}", usernamesOf(gym.getUnassignedTrainers(trainee)));

        gym.addTraining(trainee, yogaTrainer.username(), newTraining("Morning Yoga", "Yoga", LocalDate.of(2026, 12, 1)));
        gym.addTraining(trainee, fitnessTrainer.username(),
                newTraining("Strength Basics", "Fitness", LocalDate.of(2026, 12, 15)));

        log.info("Trainee Yoga trainings: {}", gym.getTraineeTrainings(trainee,
                new TraineeTrainingCriteria(null, null, null, "Yoga")));
        log.info("Trainer trainings in December: {}", gym.getTrainerTrainings(fitnessTrainer,
                new TrainerTrainingCriteria(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null)));

        gym.toggleTrainerActive(yogaTrainer);
        gym.toggleTrainerActive(yogaTrainer);
        gym.updateTrainer(yogaTrainer, newTrainer("Maria Jose", "Lopez", "Yoga"));
        gym.changeTrainerPassword(yogaTrainer, "Tr4inerPass");
        log.info("Trainer profile: {}", gym.getTrainerProfile(new Credentials(yogaTrainer.username(), "Tr4inerPass")));

        gym.toggleTraineeActive(trainee);
        gym.deleteTrainee(trainee);
        log.info("Trainer trainings after trainee deletion: {}", gym.getTrainerTrainings(fitnessTrainer,
                new TrainerTrainingCriteria(null, null, null)));
    }

    private static Credentials credentialsOf(User user) {
        return new Credentials(user.getUsername(), user.getPassword());
    }

    private static List<String> usernamesOf(List<Trainer> trainers) {
        return trainers.stream().map(trainer -> trainer.getUser().getUsername()).toList();
    }

    private static Trainee newTrainee(String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUser(new User(firstName, lastName));
        trainee.setDateOfBirth(LocalDate.of(1998, 3, 21));
        trainee.setAddress("742 Evergreen Terrace");
        return trainee;
    }

    private static Trainer newTrainer(String firstName, String lastName, String specialization) {
        Trainer trainer = new Trainer();
        trainer.setUser(new User(firstName, lastName));
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }

    private static Training newTraining(String name, String type, LocalDate date) {
        Training training = new Training();
        training.setTrainingName(name);
        training.setTrainingType(new TrainingType(type));
        training.setTrainingDate(date);
        training.setTrainingDuration(60);
        return training;
    }
}
