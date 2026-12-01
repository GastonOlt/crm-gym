package com.crm.gym.support;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;

import java.time.LocalDate;

public final class TestEntities {

    public static final TrainingType YOGA = new TrainingType("Yoga");
    public static final String STORED_PASSWORD = "secretPass";

    private TestEntities() {
    }

    public static Trainee trainee(String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setDateOfBirth(LocalDate.of(1990, 5, 10));
        trainee.setAddress("742 Evergreen Terrace");
        return trainee;
    }

    public static Trainee trainee(Long userId, String username) {
        Trainee trainee = trainee("John", "Smith");
        trainee.setUserId(userId);
        trainee.setUsername(username);
        trainee.setPassword(STORED_PASSWORD);
        trainee.setActive(true);
        return trainee;
    }

    public static Trainer trainer(String firstName, String lastName) {
        Trainer trainer = new Trainer();
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setSpecialization(YOGA);
        return trainer;
    }

    public static Trainer trainer(Long userId, String username) {
        Trainer trainer = trainer("Maria", "Lopez");
        trainer.setUserId(userId);
        trainer.setUsername(username);
        trainer.setPassword(STORED_PASSWORD);
        trainer.setActive(true);
        return trainer;
    }

    public static Training training(Long traineeId, Long trainerId) {
        Training training = new Training();
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName("Morning Yoga");
        training.setTrainingType(YOGA);
        training.setTrainingDate(LocalDate.of(2026, 1, 15));
        training.setTrainingDuration(60);
        return training;
    }

    public static Training training(Long trainingId, Long traineeId, Long trainerId) {
        Training training = training(traineeId, trainerId);
        training.setTrainingId(trainingId);
        return training;
    }
}
