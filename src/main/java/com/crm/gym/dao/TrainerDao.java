package com.crm.gym.dao;

import com.crm.gym.model.Trainer;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TrainerDao {

    Trainer save(Trainer trainer);

    Optional<Trainer> findByUsername(String username);

    Optional<Trainer> findWithTraineesByUsername(String username);

    boolean existsByUsername(String username);

    List<Trainer> findByUsernames(Collection<String> usernames);

    List<Trainer> findActiveNotAssignedToTrainee(String traineeUsername);
}
