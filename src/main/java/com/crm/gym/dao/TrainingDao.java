package com.crm.gym.dao;

import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Training;

import java.util.List;

public interface TrainingDao {

    Training save(Training training);

    List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria);

    List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria);
}
