package com.crm.gym.facade;

import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.TrainerService;
import com.crm.gym.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GymFacade {

    private final AuthenticationService authenticationService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade(AuthenticationService authenticationService, TraineeService traineeService,
                     TrainerService trainerService, TrainingService trainingService) {
        this.authenticationService = authenticationService;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }

    public Trainee authenticateTrainee(Credentials credentials) {
        return authenticationService.authenticateTrainee(credentials);
    }

    public Trainer authenticateTrainer(Credentials credentials) {
        return authenticationService.authenticateTrainer(credentials);
    }

    public Trainer getTrainerProfile(Credentials credentials) {
        return trainerService.getProfile(credentials);
    }

    public Trainee getTraineeProfile(Credentials credentials) {
        return traineeService.getProfile(credentials);
    }

    public void changeTraineePassword(Credentials credentials, String newPassword) {
        traineeService.changePassword(credentials, newPassword);
    }

    public void changeTrainerPassword(Credentials credentials, String newPassword) {
        trainerService.changePassword(credentials, newPassword);
    }

    public Trainer updateTrainer(Credentials credentials, Trainer changes) {
        return trainerService.update(credentials, changes);
    }

    public Trainee updateTrainee(Credentials credentials, Trainee changes) {
        return traineeService.update(credentials, changes);
    }

    public boolean toggleTraineeActive(Credentials credentials) {
        return traineeService.toggleActive(credentials);
    }

    public boolean toggleTrainerActive(Credentials credentials) {
        return trainerService.toggleActive(credentials);
    }

    public void deleteTrainee(Credentials credentials) {
        traineeService.delete(credentials);
    }

    public List<Training> getTraineeTrainings(Credentials credentials, TraineeTrainingCriteria criteria) {
        return trainingService.getTraineeTrainings(credentials, criteria);
    }

    public List<Training> getTrainerTrainings(Credentials credentials, TrainerTrainingCriteria criteria) {
        return trainingService.getTrainerTrainings(credentials, criteria);
    }

    public Training addTraining(Credentials traineeCredentials, String trainerUsername, Training training) {
        return trainingService.create(traineeCredentials, trainerUsername, training);
    }

    public List<Trainer> getUnassignedTrainers(Credentials traineeCredentials) {
        return traineeService.getUnassignedTrainers(traineeCredentials);
    }

    public List<Trainer> updateTraineeTrainers(Credentials traineeCredentials, List<String> trainerUsernames) {
        return traineeService.updateTrainers(traineeCredentials, trainerUsernames);
    }
}
