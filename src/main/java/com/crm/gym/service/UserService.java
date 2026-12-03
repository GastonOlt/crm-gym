package com.crm.gym.service;

import com.crm.gym.dto.Credentials;

public interface UserService {

    void changePassword(Credentials credentials, String newPassword);

    void changeActiveStatus(String username, boolean active);
}
