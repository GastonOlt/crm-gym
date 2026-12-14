package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;

import java.util.List;

public interface TraineeService {

    Credentials create(Trainee trainee);

    Trainee getProfile(String username);

    Trainee update(String username, Trainee changes);

    void delete(String username);

    List<Trainer> getUnassignedTrainers(String username);

    List<Trainer> updateTrainers(String username, List<String> trainerUsernames);
}
