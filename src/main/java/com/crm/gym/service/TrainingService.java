package com.crm.gym.service;

import com.crm.gym.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingService {

    Training create(Training training);

    Optional<Training> selectById(Long trainingId);

    List<Training> selectAll();
}
