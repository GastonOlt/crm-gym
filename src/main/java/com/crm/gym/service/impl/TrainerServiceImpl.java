package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainer;
import com.crm.gym.service.TrainerService;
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
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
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
    public Trainer create(Trainer trainer) {
        validate(trainer);
        trainer.setUsername(usernameGenerator.generate(trainer.getFirstName(), trainer.getLastName()));
        trainer.setPassword(passwordGenerator.generate());
        trainer.setActive(true);
        Trainer created = trainerDao.save(trainer);
        log.info("Trainer created: id={}, username={}", created.getUserId(), created.getUsername());
        return created;
    }

    @Override
    public Trainer update(Trainer trainer) {
        validate(trainer);
        Trainer existing = findExisting(trainer.getUserId());
        trainer.setUsername(existing.getUsername());
        trainer.setPassword(existing.getPassword());
        Trainer updated = trainerDao.update(trainer);
        log.info("Trainer updated: id={}, username={}", updated.getUserId(), updated.getUsername());
        return updated;
    }

    @Override
    public Optional<Trainer> selectById(Long trainerId) {
        log.debug("Selecting trainer by id={}", trainerId);
        return trainerDao.findById(trainerId);
    }

    @Override
    public List<Trainer> selectAll() {
        List<Trainer> trainers = trainerDao.findAll();
        log.debug("Selected {} trainers", trainers.size());
        return trainers;
    }

    private Trainer findExisting(Long trainerId) {
        return trainerDao.findById(trainerId).orElseThrow(() -> reportNotFound(trainerId));
    }

    private EntityNotFoundException reportNotFound(Long trainerId) {
        log.warn("Trainer not found: id={}", trainerId);
        return new EntityNotFoundException(Trainer.class, trainerId);
    }

    private static void validate(Trainer trainer) {
        requirePresent(trainer, "trainer");
        requireText(trainer.getFirstName(), "firstName");
        requireText(trainer.getLastName(), "lastName");
        requirePresent(trainer.getSpecialization(), "specialization");
    }
}
