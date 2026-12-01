package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.TrainerService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.crm.gym.service.impl.Preconditions.requireNames;
import static com.crm.gym.service.impl.Preconditions.requirePresent;
import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;
    private AuthenticationService authenticationService;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Autowired
    public void setAuthenticationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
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
    @Transactional
    public Trainer create(Trainer trainer) {
        requirePresent(trainer, "trainer");
        User user = trainer.getUser();
        requireNames(user);
        requirePresent(trainer.getSpecialization(), "specialization");
        String specialization = trainer.getSpecialization().getTrainingTypeName();
        requireText(specialization, "specialization");
        trainer.setSpecialization(findTrainingType(specialization));
        user.setUsername(usernameGenerator.generate(user.getFirstName(), user.getLastName()));
        user.setPassword(passwordGenerator.generate());
        user.setActive(true);
        Trainer created = trainerDao.save(trainer);
        log.info("Trainer created: id={}, username={}", created.getId(), user.getUsername());
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getProfile(Credentials credentials) {
        Trainer trainer = authenticationService.authenticateTrainer(credentials);
        log.debug("Trainer profile selected: username={}", trainer.getUser().getUsername());
        return trainer;
    }

    @Override
    @Transactional
    public void changePassword(Credentials credentials, String newPassword) {
        Trainer trainer = authenticationService.authenticateTrainer(credentials);
        requireText(newPassword, "newPassword");
        trainer.getUser().setPassword(newPassword);
        log.info("Trainer password changed: username={}", trainer.getUser().getUsername());
    }

    @Override
    @Transactional
    public Trainer update(Credentials credentials, Trainer changes) {
        Trainer trainer = authenticationService.authenticateTrainer(credentials);
        requirePresent(changes, "trainer");
        requireNames(changes.getUser());
        User user = trainer.getUser();
        user.setFirstName(changes.getUser().getFirstName());
        user.setLastName(changes.getUser().getLastName());
        log.info("Trainer updated: username={}", user.getUsername());
        return trainer;
    }

    @Override
    @Transactional
    public boolean toggleActive(Credentials credentials) {
        Trainer trainer = authenticationService.authenticateTrainer(credentials);
        User user = trainer.getUser();
        user.setActive(!user.isActive());
        log.info("Trainer {}: username={}", user.isActive() ? "activated" : "deactivated", user.getUsername());
        return user.isActive();
    }

    private TrainingType findTrainingType(String trainingTypeName) {
        return trainingTypeDao.findByName(trainingTypeName).orElseThrow(() -> {
            log.warn("Trainer rejected, unknown training type: {}", trainingTypeName);
            return new EntityNotFoundException(TrainingType.class, trainingTypeName);
        });
    }
}
