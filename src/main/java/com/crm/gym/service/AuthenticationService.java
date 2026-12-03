package com.crm.gym.service;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;

public interface AuthenticationService {

    AuthenticatedUser authenticate(Credentials credentials);
}
