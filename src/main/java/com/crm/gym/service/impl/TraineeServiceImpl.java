package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.User;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.crm.gym.service.impl.Preconditions.requireNames;
import static com.crm.gym.service.impl.Preconditions.requirePresent;
import static com.crm.gym.service.impl.Preconditions.requireText;

@Service
public class TraineeServiceImpl implements TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private AuthenticationService authenticationService;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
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
    public Trainee create(Trainee trainee) {
        requirePresent(trainee, "trainee");
        User user = trainee.getUser();
        requireNames(user);
        user.setUsername(usernameGenerator.generate(user.getFirstName(), user.getLastName()));
        user.setPassword(passwordGenerator.generate());
        user.setActive(true);
        Trainee created = traineeDao.save(trainee);
        log.info("Trainee created: id={}, username={}", created.getId(), user.getUsername());
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getProfile(Credentials credentials) {
        Trainee trainee = authenticateWithTrainers(credentials);
        log.debug("Trainee profile selected: username={}", trainee.getUser().getUsername());
        return trainee;
    }

    @Override
    @Transactional
    public void changePassword(Credentials credentials, String newPassword) {
        Trainee trainee = authenticationService.authenticateTrainee(credentials);
        requireText(newPassword, "newPassword");
        trainee.getUser().setPassword(newPassword);
        log.info("Trainee password changed: username={}", trainee.getUser().getUsername());
    }

    @Override
    @Transactional
    public Trainee update(Credentials credentials, Trainee changes) {
        Trainee trainee = authenticationService.authenticateTrainee(credentials);
        requirePresent(changes, "trainee");
        requireNames(changes.getUser());
        User user = trainee.getUser();
        user.setFirstName(changes.getUser().getFirstName());
        user.setLastName(changes.getUser().getLastName());
        trainee.setDateOfBirth(changes.getDateOfBirth());
        trainee.setAddress(changes.getAddress());
        log.info("Trainee updated: username={}", user.getUsername());
        return trainee;
    }

    @Override
    @Transactional
    public boolean toggleActive(Credentials credentials) {
        Trainee trainee = authenticationService.authenticateTrainee(credentials);
        User user = trainee.getUser();
        user.setActive(!user.isActive());
        log.info("Trainee {}: username={}", user.isActive() ? "activated" : "deactivated", user.getUsername());
        return user.isActive();
    }

    @Override
    @Transactional
    public void delete(Credentials credentials) {
        Trainee trainee = authenticationService.authenticateTrainee(credentials);
        traineeDao.delete(trainee);
        log.info("Trainee deleted with its trainings: username={}", trainee.getUser().getUsername());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(Credentials credentials) {
        String username = authenticationService.authenticateTrainee(credentials).getUser().getUsername();
        List<Trainer> trainers = trainerDao.findActiveNotAssignedToTrainee(username);
        log.debug("Found {} active trainers not assigned to trainee username={}", trainers.size(), username);
        return trainers;
    }

    @Override
    @Transactional
    public List<Trainer> updateTrainers(Credentials credentials, List<String> trainerUsernames) {
        Trainee trainee = authenticateWithTrainers(credentials);
        requirePresent(trainerUsernames, "trainerUsernames");
        Set<String> requested = new HashSet<>(trainerUsernames);
        List<Trainer> trainers = trainerDao.findByUsernames(requested);
        requireAllFound(requested, trainers);
        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(trainers);
        log.info("Trainee trainers updated: username={}, trainers={}", trainee.getUser().getUsername(), requested);
        return trainers;
    }

    private Trainee authenticateWithTrainers(Credentials credentials) {
        String username = authenticationService.authenticateTrainee(credentials).getUser().getUsername();
        return traineeDao.findWithTrainersByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(Trainee.class, username));
    }

    private static void requireAllFound(Set<String> requested, List<Trainer> found) {
        Set<String> missing = new HashSet<>(requested);
        found.forEach(trainer -> missing.remove(trainer.getUser().getUsername()));
        if (!missing.isEmpty()) {
            log.warn("Trainers update rejected, unknown trainers: {}", missing);
            throw new EntityNotFoundException(Trainer.class, String.join(", ", missing));
        }
    }
}
