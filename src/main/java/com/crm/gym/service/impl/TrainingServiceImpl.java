package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.crm.gym.service.impl.Preconditions.requirePositive;
import static com.crm.gym.service.impl.Preconditions.requirePresent;
import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class TrainingServiceImpl implements TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);

    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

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

    @Override
    public Training create(Training training) {
        validate(training);
        requireReferencedUsersExist(training);
        Training created = trainingDao.save(training);
        log.info("Training created: id={}, name={}, traineeId={}, trainerId={}",
                created.getTrainingId(), created.getTrainingName(), created.getTraineeId(), created.getTrainerId());
        return created;
    }

    @Override
    public Optional<Training> selectById(Long trainingId) {
        log.debug("Selecting training by id={}", trainingId);
        return trainingDao.findById(trainingId);
    }

    @Override
    public List<Training> selectAll() {
        List<Training> trainings = trainingDao.findAll();
        log.debug("Selected {} trainings", trainings.size());
        return trainings;
    }

    private void requireReferencedUsersExist(Training training) {
        if (traineeDao.findById(training.getTraineeId()).isEmpty()) {
            throw reportMissingUser(Trainee.class, training.getTraineeId());
        }
        if (trainerDao.findById(training.getTrainerId()).isEmpty()) {
            throw reportMissingUser(Trainer.class, training.getTrainerId());
        }
    }

    private static EntityNotFoundException reportMissingUser(Class<?> userType, Long userId) {
        log.warn("Training rejected: {} with id={} not found", userType.getSimpleName(), userId);
        return new EntityNotFoundException(userType, userId);
    }

    private static void validate(Training training) {
        requirePresent(training, "training");
        requirePresent(training.getTraineeId(), "traineeId");
        requirePresent(training.getTrainerId(), "trainerId");
        requireText(training.getTrainingName(), "trainingName");
        requirePresent(training.getTrainingType(), "trainingType");
        requirePresent(training.getTrainingDate(), "trainingDate");
        requirePositive(training.getTrainingDuration(), "trainingDuration");
    }
}
