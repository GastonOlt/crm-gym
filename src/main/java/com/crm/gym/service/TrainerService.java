package com.crm.gym.service;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.Trainer;

public interface TrainerService {

    Trainer create(Trainer trainer);

    Trainer getProfile(Credentials credentials);

    void changePassword(Credentials credentials, String newPassword);

    Trainer update(Credentials credentials, Trainer changes);

    boolean toggleActive(Credentials credentials);
}
