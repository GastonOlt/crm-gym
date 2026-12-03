package com.crm.gym.dao;

import com.crm.gym.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findByUsername(String username);

    List<String> findUsernamesStartingWith(String prefix);
}
