package com.crm.gym.service.impl;

import com.crm.gym.dao.UserDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.User;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private UserDao userDao;
    private AuthenticationService authenticationService;

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    @Autowired
    public void setAuthenticationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    @Transactional
    public void changePassword(Credentials credentials, String newPassword) {
        String username = authenticationService.authenticate(credentials).username();
        requireText(newPassword, "newPassword");
        if (newPassword.equals(credentials.password())) {
            throw new IllegalArgumentException("newPassword must be different from oldPassword");
        }
        findUser(username).setPassword(newPassword);
        log.info("Password changed: username={}", username);
    }

    @Override
    @Transactional
    public void changeActiveStatus(String username, boolean active) {
        User user = findUser(username);
        if (user.isActive() == active) {
            log.warn("Status change rejected, user already {}: username={}", describe(active), username);
            throw new ConflictException("User '" + username + "' is already " + describe(active));
        }
        user.setActive(active);
        log.info("User {}: username={}", active ? "activated" : "deactivated", username);
    }

    private User findUser(String username) {
        return userDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(User.class, username));
    }

    private static String describe(boolean active) {
        return active ? "active" : "inactive";
    }
}
