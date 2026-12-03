package com.crm.gym.service;

import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Training;

import java.util.List;

public interface TrainingService {

    Training create(String traineeUsername, String trainerUsername, Training training);

    List<Training> getTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria);

    List<Training> getTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria);
}
