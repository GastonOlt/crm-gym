package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Training;

import java.util.List;

public interface TrainingService {

    Training create(Credentials traineeCredentials, String trainerUsername, Training training);

    List<Training> getTraineeTrainings(Credentials credentials, TraineeTrainingCriteria criteria);

    List<Training> getTrainerTrainings(Credentials credentials, TrainerTrainingCriteria criteria);
}
