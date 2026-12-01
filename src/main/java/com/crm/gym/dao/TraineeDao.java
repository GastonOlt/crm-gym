package com.crm.gym.dao;

import com.crm.gym.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeDao {

    Trainee save(Trainee trainee);

    Trainee update(Trainee trainee);

    boolean deleteById(Long id);

    Optional<Trainee> findById(Long id);

    List<Trainee> findAll();
}
