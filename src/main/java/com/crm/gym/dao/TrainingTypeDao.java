package com.crm.gym.dao;

import com.crm.gym.model.TrainingType;

import java.util.List;
import java.util.Optional;

public interface TrainingTypeDao {

    List<TrainingType> findAll();

    Optional<TrainingType> findById(Long id);
}
