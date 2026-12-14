package com.crm.gym.service;

import com.crm.gym.dto.Credentials;

public interface AuthenticationService {

    String login(Credentials credentials);
}
