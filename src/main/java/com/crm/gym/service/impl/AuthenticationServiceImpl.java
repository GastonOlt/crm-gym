package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.UserDao;
import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.UserRole;
import com.crm.gym.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crm.gym.service.impl.Preconditions.requirePresent;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    private UserDao userDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private GymMetrics gymMetrics;

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setGymMetrics(GymMetrics gymMetrics) {
        this.gymMetrics = gymMetrics;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticatedUser authenticate(Credentials credentials) {
        requirePresent(credentials, "credentials");
        String username = credentials.username();
        userDao.findByUsername(username)
                .filter(user -> user.getPassword().equals(credentials.password()))
                .orElseThrow(() -> authenticationFailed(username));
        AuthenticatedUser authenticated = new AuthenticatedUser(username, resolveRole(username));
        gymMetrics.authenticationSucceeded();
        log.debug("User authenticated: username={}, role={}", username, authenticated.role());
        return authenticated;
    }

    private UserRole resolveRole(String username) {
        if (traineeDao.existsByUsername(username)) {
            return UserRole.TRAINEE;
        }
        if (trainerDao.existsByUsername(username)) {
            return UserRole.TRAINER;
        }
        log.error("User without trainee or trainer profile: username={}", username);
        throw new AuthenticationException();
    }

    private AuthenticationException authenticationFailed(String username) {
        gymMetrics.authenticationFailed();
        log.warn("Authentication failed: username={}", username);
        return new AuthenticationException();
    }
}
