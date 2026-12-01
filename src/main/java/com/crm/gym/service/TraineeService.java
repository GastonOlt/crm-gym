package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;

import java.util.List;

public interface TraineeService {

    Trainee create(Trainee trainee);

    Trainee getProfile(Credentials credentials);

    void changePassword(Credentials credentials, String newPassword);

    Trainee update(Credentials credentials, Trainee changes);

    boolean toggleActive(Credentials credentials);

    void delete(Credentials credentials);

    List<Trainer> getUnassignedTrainers(Credentials credentials);

    List<Trainer> updateTrainers(Credentials credentials, List<String> trainerUsernames);
}
