package com.crm.gym.dao;

import com.crm.gym.model.Trainee;

import java.util.Optional;

public interface TraineeDao {

    Trainee save(Trainee trainee);

    Optional<Trainee> findByUsername(String username);

    Optional<Trainee> findWithTrainersByUsername(String username);

    void delete(Trainee trainee);
}
