package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.crm.gym.service.impl.Preconditions.requirePresent;
import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class TraineeServiceImpl implements TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao traineeDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    @Override
    public Trainee create(Trainee trainee) {
        validate(trainee);
        trainee.setUsername(usernameGenerator.generate(trainee.getFirstName(), trainee.getLastName()));
        trainee.setPassword(passwordGenerator.generate());
        trainee.setActive(true);
        Trainee created = traineeDao.save(trainee);
        log.info("Trainee created: id={}, username={}", created.getUserId(), created.getUsername());
        return created;
    }

    @Override
    public Trainee update(Trainee trainee) {
        validate(trainee);
        Trainee existing = findExisting(trainee.getUserId());
        trainee.setUsername(existing.getUsername());
        trainee.setPassword(existing.getPassword());
        Trainee updated = traineeDao.update(trainee);
        log.info("Trainee updated: id={}, username={}", updated.getUserId(), updated.getUsername());
        return updated;
    }

    @Override
    public void delete(Long traineeId) {
        if (!traineeDao.deleteById(traineeId)) {
            throw reportNotFound(traineeId);
        }
        log.info("Trainee deleted: id={}", traineeId);
    }

    @Override
    public Optional<Trainee> selectById(Long traineeId) {
        log.debug("Selecting trainee by id={}", traineeId);
        return traineeDao.findById(traineeId);
    }

    @Override
    public List<Trainee> selectAll() {
        List<Trainee> trainees = traineeDao.findAll();
        log.debug("Selected {} trainees", trainees.size());
        return trainees;
    }

    private Trainee findExisting(Long traineeId) {
        return traineeDao.findById(traineeId).orElseThrow(() -> reportNotFound(traineeId));
    }

    private EntityNotFoundException reportNotFound(Long traineeId) {
        log.warn("Trainee not found: id={}", traineeId);
        return new EntityNotFoundException(Trainee.class, traineeId);
    }

    private static void validate(Trainee trainee) {
        requirePresent(trainee, "trainee");
        requireText(trainee.getFirstName(), "firstName");
        requireText(trainee.getLastName(), "lastName");
    }
}
