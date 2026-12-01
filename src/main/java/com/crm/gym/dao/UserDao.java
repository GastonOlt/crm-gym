package com.crm.gym.dao;

import java.util.List;

public interface UserDao {

    List<String> findUsernamesStartingWith(String prefix);
}
