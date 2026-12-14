package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import com.crm.gym.service.TrainerService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static com.crm.gym.service.impl.Preconditions.requireNames;
import static com.crm.gym.service.impl.Preconditions.requirePresent;

@Service
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;
    private PasswordEncoder passwordEncoder;
    private GymMetrics gymMetrics;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    public void setGymMetrics(GymMetrics gymMetrics) {
        this.gymMetrics = gymMetrics;
    }

    @Override
    @Transactional
    public Credentials create(Trainer trainer) {
        requirePresent(trainer, "trainer");
        User user = trainer.getUser();
        requireNames(user);
        requirePresent(trainer.getSpecialization(), "specialization");
        trainer.setSpecialization(findTrainingType(trainer.getSpecialization().getId()));
        user.setUsername(usernameGenerator.generate(user.getFirstName(), user.getLastName()));
        String rawPassword = passwordGenerator.generate();
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        Trainer created = trainerDao.save(trainer);
        gymMetrics.trainerRegistered();
        log.info("Trainer created: id={}, username={}", created.getId(), user.getUsername());
        return new Credentials(user.getUsername(), rawPassword);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getProfile(String username) {
        Trainer trainer = findWithTrainees(username);
        log.debug("Trainer profile selected: username={}", username);
        return trainer;
    }

    @Override
    @Transactional
    public Trainer update(String username, Trainer changes) {
        requirePresent(changes, "trainer");
        requireNames(changes.getUser());
        Trainer trainer = findWithTrainees(username);
        requireSameSpecialization(trainer, changes.getSpecialization());
        User user = trainer.getUser();
        user.setFirstName(changes.getUser().getFirstName());
        user.setLastName(changes.getUser().getLastName());
        user.setActive(changes.getUser().isActive());
        log.info("Trainer updated: username={}", username);
        return trainer;
    }

    private Trainer findWithTrainees(String username) {
        return trainerDao.findWithTraineesByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(Trainer.class, username));
    }

    private TrainingType findTrainingType(Long id) {
        requirePresent(id, "specialization");
        return trainingTypeDao.findById(id).orElseThrow(() -> {
            log.warn("Trainer rejected, unknown training type id: {}", id);
            return new EntityNotFoundException(TrainingType.class, id);
        });
    }

    private static void requireSameSpecialization(Trainer trainer, TrainingType requested) {
        if (requested != null && requested.getId() != null
                && !Objects.equals(requested.getId(), trainer.getSpecialization().getId())) {
            log.warn("Trainer update rejected, specialization is read-only: username={}",
                    trainer.getUser().getUsername());
            throw new IllegalArgumentException("specialization is read-only and cannot be changed");
        }
    }
}
