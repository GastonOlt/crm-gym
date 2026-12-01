package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.User;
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

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee authenticateTrainee(Credentials credentials) {
        requirePresent(credentials, "credentials");
        Trainee trainee = traineeDao.findByUsername(credentials.username())
                .filter(found -> passwordMatches(found.getUser(), credentials))
                .orElseThrow(() -> authenticationFailed("Trainee", credentials));
        log.debug("Trainee authenticated: username={}", credentials.username());
        return trainee;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer authenticateTrainer(Credentials credentials) {
        requirePresent(credentials, "credentials");
        Trainer trainer = trainerDao.findByUsername(credentials.username())
                .filter(found -> passwordMatches(found.getUser(), credentials))
                .orElseThrow(() -> authenticationFailed("Trainer", credentials));
        log.debug("Trainer authenticated: username={}", credentials.username());
        return trainer;
    }

    private static boolean passwordMatches(User user, Credentials credentials) {
        return user.getPassword().equals(credentials.password());
    }

    private static AuthenticationException authenticationFailed(String profile, Credentials credentials) {
        log.warn("{} authentication failed: username={}", profile, credentials.username());
        return new AuthenticationException();
    }
}
