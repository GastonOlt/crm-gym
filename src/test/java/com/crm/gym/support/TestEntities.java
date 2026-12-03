package com.crm.gym.support;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

public final class TestEntities {

    public static final String PASSWORD = "secretPass";
    public static final String YOGA = "Yoga";
    public static final String FITNESS = "Fitness";

    private TestEntities() {
    }

    public static Credentials credentials(String username) {
        return new Credentials(username, PASSWORD);
    }

    public static User user(String username) {
        User user = new User("John", "Smith");
        user.setUsername(username);
        user.setPassword(PASSWORD);
        user.setActive(true);
        return user;
    }

    public static Trainee trainee(String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUser(new User(firstName, lastName));
        trainee.setDateOfBirth(LocalDate.of(1990, 5, 10));
        trainee.setAddress("742 Evergreen Terrace");
        return trainee;
    }

    public static Trainee trainee(String username) {
        Trainee trainee = trainee("John", "Smith");
        trainee.setUser(user(username));
        return trainee;
    }

    public static Trainer trainer(String firstName, String lastName, String specialization) {
        Trainer trainer = new Trainer();
        trainer.setUser(new User(firstName, lastName));
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }

    public static Trainer trainer(String username) {
        Trainer trainer = trainer("Maria", "Lopez", YOGA);
        trainer.setUser(user(username));
        return trainer;
    }

    public static TrainingType trainingType(Long id, String name) {
        TrainingType trainingType = TrainingType.reference(id);
        ReflectionTestUtils.setField(trainingType, "trainingTypeName", name);
        return trainingType;
    }

    public static Training training(String trainingTypeName, LocalDate trainingDate) {
        Training training = new Training();
        training.setTrainingName(trainingTypeName + " session");
        training.setTrainingType(new TrainingType(trainingTypeName));
        training.setTrainingDate(trainingDate);
        training.setTrainingDuration(60);
        return training;
    }
}
