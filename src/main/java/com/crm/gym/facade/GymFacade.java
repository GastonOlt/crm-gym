package com.crm.gym.facade;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.TrainerService;
import com.crm.gym.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }
    public Trainee createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }
    public Trainee updateTrainee(Trainee trainee) {
        return traineeService.update(trainee);
    }
    public void deleteTrainee(Long traineeId) {
        traineeService.delete(traineeId);
    }
    public Optional<Trainee> selectTrainee(Long traineeId) {
        return traineeService.selectById(traineeId);
    }

    public List<Trainee> selectAllTrainees() {
        return traineeService.selectAll();
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerService.update(trainer);
    }

    public Optional<Trainer> selectTrainer(Long trainerId) {
        return trainerService.selectById(trainerId);
    }

    public List<Trainer> selectAllTrainers() {
        return trainerService.selectAll();
    }

    public Training createTraining(Training training) {
        return trainingService.create(training);
    }

    public Optional<Training> selectTraining(Long trainingId) {
        return trainingService.selectById(trainingId);
    }

    public List<Training> selectAllTrainings() {
        return trainingService.selectAll();
    }
}
