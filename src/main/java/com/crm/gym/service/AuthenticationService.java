package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;

public interface AuthenticationService {

    Trainee authenticateTrainee(Credentials credentials);

    Trainer authenticateTrainer(Credentials credentials);
}
