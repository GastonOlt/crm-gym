package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.crm.gym.service.impl.Preconditions.requirePositive;
import static com.crm.gym.service.impl.Preconditions.requirePresent;
import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class TrainingServiceImpl implements TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);

    private TrainingDao trainingDao;
    private TrainerDao trainerDao;
    private AuthenticationService authenticationService;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setAuthenticationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    @Transactional
    public Training create(Credentials traineeCredentials, String trainerUsername, Training training) {
        Trainee trainee = authenticationService.authenticateTrainee(traineeCredentials);
        requireText(trainerUsername, "trainerUsername");
        validate(training);
        requireActive(trainee.getUser(), "Trainee");
        Trainer trainer = trainerDao.findByUsername(trainerUsername).orElseThrow(() -> {
            log.warn("Training rejected: trainer '{}' not found", trainerUsername);
            return new EntityNotFoundException(Trainer.class, trainerUsername);
        });
        requireActive(trainer.getUser(), "Trainer");
        TrainingType specialization = requireMatchingSpecialization(trainer, training.getTrainingType());
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(specialization);
        trainee.getTrainers().add(trainer);
        Training created = trainingDao.save(training);
        log.info("Training created: id={}, name={}, trainee={}, trainer={}", created.getId(),
                created.getTrainingName(), trainee.getUser().getUsername(), trainerUsername);
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(Credentials credentials, TraineeTrainingCriteria criteria) {
        String username = authenticationService.authenticateTrainee(credentials).getUser().getUsername();
        requirePresent(criteria, "criteria");
        List<Training> trainings = trainingDao.findTraineeTrainings(username, criteria);
        log.debug("Found {} trainings for trainee username={} matching {}", trainings.size(), username, criteria);
        return trainings;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(Credentials credentials, TrainerTrainingCriteria criteria) {
        String username = authenticationService.authenticateTrainer(credentials).getUser().getUsername();
        requirePresent(criteria, "criteria");
        List<Training> trainings = trainingDao.findTrainerTrainings(username, criteria);
        log.debug("Found {} trainings for trainer username={} matching {}", trainings.size(), username, criteria);
        return trainings;
    }

    private static void validate(Training training) {
        requirePresent(training, "training");
        requireText(training.getTrainingName(), "trainingName");
        requirePresent(training.getTrainingType(), "trainingType");
        requireText(training.getTrainingType().getTrainingTypeName(), "trainingType");
        requirePresent(training.getTrainingDate(), "trainingDate");
        requirePositive(training.getTrainingDuration(), "trainingDuration");
    }

    private static void requireActive(User user, String profile) {
        if (!user.isActive()) {
            log.warn("Training rejected: {} '{}' is not active", profile, user.getUsername());
            throw new IllegalStateException(profile + " '" + user.getUsername() + "' is not active");
        }
    }

    private static TrainingType requireMatchingSpecialization(Trainer trainer, TrainingType requested) {
        TrainingType specialization = trainer.getSpecialization();
        if (!specialization.getTrainingTypeName().equals(requested.getTrainingTypeName())) {
            log.warn("Training rejected: type '{}' does not match specialization '{}' of trainer '{}'",
                    requested.getTrainingTypeName(), specialization.getTrainingTypeName(),
                    trainer.getUser().getUsername());
            throw new IllegalArgumentException("Training type '" + requested.getTrainingTypeName()
                    + "' does not match trainer specialization '" + specialization.getTrainingTypeName() + "'");
        }
        return specialization;
    }
}
