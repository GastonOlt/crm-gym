package com.crm.gym.service.credentials;

import com.crm.gym.dao.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class UsernameGenerator {

    private static final Logger log = LoggerFactory.getLogger(UsernameGenerator.class);
    private static final String SEPARATOR = ".";

    private UserDao userDao;

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    public String generate(String firstName, String lastName) {
        String baseUsername = firstName.trim() + SEPARATOR + lastName.trim();
        Set<String> takenUsernames = new HashSet<>(userDao.findUsernamesStartingWith(baseUsername));
        String username = takenUsernames.contains(baseUsername)
                ? appendFirstFreeSerial(baseUsername, takenUsernames)
                : baseUsername;
        log.debug("Generated username {}", username);
        return username;
    }

    private static String appendFirstFreeSerial(String baseUsername, Set<String> takenUsernames) {
        int serial = 1;
        while (takenUsernames.contains(baseUsername + serial)) {
            serial++;
        }
        return baseUsername + serial;
    }
}
