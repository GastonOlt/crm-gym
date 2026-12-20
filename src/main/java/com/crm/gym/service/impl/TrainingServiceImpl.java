package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.exception.ConflictException;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.User;
import com.crm.gym.service.TrainingService;
import com.crm.gym.workload.ActionType;
import com.crm.gym.workload.TrainerWorkloadEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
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
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private GymMetrics gymMetrics;
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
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

    @Autowired
    public void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Training create(String traineeUsername, String trainerUsername, Training training) {
        requireText(traineeUsername, "traineeUsername");
        requireText(trainerUsername, "trainerUsername");
        validate(training);
        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> notFound(Trainee.class, traineeUsername));
        Trainer trainer = trainerDao.findByUsername(trainerUsername)
                .orElseThrow(() -> notFound(Trainer.class, trainerUsername));
        requireActive(trainee.getUser(), "Trainee");
        requireActive(trainer.getUser(), "Trainer");
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainer.getSpecialization());
        trainee.getTrainers().add(trainer);
        Training created = trainingDao.save(training);
        gymMetrics.trainingCreated();
        eventPublisher.publishEvent(TrainerWorkloadEvent.of(created, ActionType.ADD));
        log.info("Training created: id={}, name={}, trainee={}, trainer={}", created.getId(),
                created.getTrainingName(), traineeUsername, trainerUsername);
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria) {
        requirePresent(criteria, "criteria");
        List<Training> trainings = trainingDao.findTraineeTrainings(traineeUsername, criteria);
        log.debug("Found {} trainings for trainee username={} matching {}", trainings.size(), traineeUsername,
                criteria);
        return trainings;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria) {
        requirePresent(criteria, "criteria");
        List<Training> trainings = trainingDao.findTrainerTrainings(trainerUsername, criteria);
        log.debug("Found {} trainings for trainer username={} matching {}", trainings.size(), trainerUsername,
                criteria);
        return trainings;
    }

    private static void validate(Training training) {
        requirePresent(training, "training");
        requireText(training.getTrainingName(), "trainingName");
        requirePresent(training.getTrainingDate(), "trainingDate");
        requirePositive(training.getTrainingDuration(), "trainingDuration");
    }

    private static void requireActive(User user, String profile) {
        if (!user.isActive()) {
            log.warn("Training rejected: {} '{}' is not active", profile, user.getUsername());
            throw new ConflictException(profile + " '" + user.getUsername() + "' is not active");
        }
    }

    private static EntityNotFoundException notFound(Class<?> type, String username) {
        log.warn("Training rejected: {} '{}' not found", type.getSimpleName(), username);
        return new EntityNotFoundException(type, username);
    }
}
