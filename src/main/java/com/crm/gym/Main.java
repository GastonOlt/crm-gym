package com.crm.gym;

import com.crm.gym.config.AppConfig;
import com.crm.gym.facade.GymFacade;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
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
        logState(gym, "Initial");

        Trainee trainee = gym.createTrainee(newTrainee("John", "Smith", "10 Downing Street"));
        Trainer trainer = gym.createTrainer(newTrainer("Laura", "Gomez", "Pilates"));
        gym.createTraining(newTraining(trainee, trainer));

        Trainee changes = newTrainee("Johnny", "Smith", "1600 Pennsylvania Avenue");
        changes.setUserId(trainee.getUserId());
        changes.setActive(true);
        gym.updateTrainee(changes);
        gym.selectTrainee(trainee.getUserId())
                .ifPresent(updated -> log.info("Selected trainee id={} firstName={} username={}",
                        updated.getUserId(), updated.getFirstName(), updated.getUsername()));

        Trainee duplicate = gym.createTrainee(newTrainee("John", "Smith", "12 Grimmauld Place"));
        gym.deleteTrainee(duplicate.getUserId());

        logState(gym, "Final");
    }

    private static void logState(GymFacade gym, String stage) {
        List<Trainee> trainees = gym.selectAllTrainees();
        List<Trainer> trainers = gym.selectAllTrainers();
        List<Training> trainings = gym.selectAllTrainings();
        log.info("{} state: {} trainees, {} trainers, {} trainings", stage, trainees.size(), trainers.size(), trainings.size());
        trainees.forEach(trainee -> log.info("Trainee id={} username={} active={}",
                trainee.getUserId(), trainee.getUsername(), trainee.isActive()));
        trainers.forEach(trainer -> log.info("Trainer id={} username={} specialization={}",
                trainer.getUserId(), trainer.getUsername(), trainer.getSpecialization().trainingTypeName()));
        trainings.forEach(training -> log.info("Training id={} name={} traineeId={} trainerId={} date={}",
                training.getTrainingId(), training.getTrainingName(), training.getTraineeId(),
                training.getTrainerId(), training.getTrainingDate()));
    }

    private static Trainee newTrainee(String firstName, String lastName, String address) {
        Trainee trainee = new Trainee();
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setDateOfBirth(LocalDate.of(1998, 3, 21));
        trainee.setAddress(address);
        return trainee;
    }

    private static Trainer newTrainer(String firstName, String lastName, String specialization) {
        Trainer trainer = new Trainer();
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }

    private static Training newTraining(Trainee trainee, Trainer trainer) {
        Training training = new Training();
        training.setTraineeId(trainee.getUserId());
        training.setTrainerId(trainer.getUserId());
        training.setTrainingName("Pilates Intro");
        training.setTrainingType(trainer.getSpecialization());
        training.setTrainingDate(LocalDate.of(2026, 12, 1));
        training.setTrainingDuration(55);
        return training;
    }
}
