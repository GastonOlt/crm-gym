package com.crm.gym.dao;

import com.crm.gym.model.TrainingType;

import java.util.Optional;

public interface TrainingTypeDao {

    Optional<TrainingType> findByName(String trainingTypeName);
}
