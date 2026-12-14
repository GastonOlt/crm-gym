package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainer;

public interface TrainerService {

    Credentials create(Trainer trainer);

    Trainer getProfile(String username);

    Trainer update(String username, Trainer changes);
}
