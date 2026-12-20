package com.crm.gym.service.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.EntityNotFoundException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.User;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.credentials.PasswordGenerator;
import com.crm.gym.service.credentials.UsernameGenerator;
import com.crm.gym.workload.ActionType;
import com.crm.gym.workload.TrainerWorkloadEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.crm.gym.service.impl.Preconditions.requireNames;
import static com.crm.gym.service.impl.Preconditions.requirePresent;

@Service
public class TraineeServiceImpl implements TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;
    private PasswordEncoder passwordEncoder;
    private GymMetrics gymMetrics;
    private ApplicationEventPublisher eventPublisher;
    private Clock clock;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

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

    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    public void setGymMetrics(GymMetrics gymMetrics) {
        this.gymMetrics = gymMetrics;
    }

    @Autowired
    public void setEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Autowired
    public void setClock(Clock clock) {
        this.clock = clock;
    }

    @Override
    @Transactional
    public Credentials create(Trainee trainee) {
        requirePresent(trainee, "trainee");
        User user = trainee.getUser();
        requireNames(user);
        user.setUsername(usernameGenerator.generate(user.getFirstName(), user.getLastName()));
        String rawPassword = passwordGenerator.generate();
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        Trainee created = traineeDao.save(trainee);
        gymMetrics.traineeRegistered();
        log.info("Trainee created: id={}, username={}", created.getId(), user.getUsername());
        return new Credentials(user.getUsername(), rawPassword);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getProfile(String username) {
        Trainee trainee = findWithTrainers(username);
        log.debug("Trainee profile selected: username={}", username);
        return trainee;
    }

    @Override
    @Transactional
    public Trainee update(String username, Trainee changes) {
        requirePresent(changes, "trainee");
        requireNames(changes.getUser());
        Trainee trainee = findWithTrainers(username);
        User user = trainee.getUser();
        user.setFirstName(changes.getUser().getFirstName());
        user.setLastName(changes.getUser().getLastName());
        user.setActive(changes.getUser().isActive());
        trainee.setDateOfBirth(changes.getDateOfBirth());
        trainee.setAddress(changes.getAddress());
        log.info("Trainee updated: username={}", username);
        return trainee;
    }

    @Override
    @Transactional
    public void delete(String username) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(Trainee.class, username));
        List<TrainerWorkloadEvent> cancelledTrainings = cancelledTrainings(trainee);
        traineeDao.delete(trainee);
        cancelledTrainings.forEach(eventPublisher::publishEvent);
        log.info("Trainee deleted with its trainings: username={}, cancelledUpcomingTrainings={}", username,
                cancelledTrainings.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username) {
        if (!traineeDao.existsByUsername(username)) {
            throw new EntityNotFoundException(Trainee.class, username);
        }
        List<Trainer> trainers = trainerDao.findActiveNotAssignedToTrainee(username);
        log.debug("Found {} active trainers not assigned to trainee username={}", trainers.size(), username);
        return trainers;
    }

    @Override
    @Transactional
    public List<Trainer> updateTrainers(String username, List<String> trainerUsernames) {
        requirePresent(trainerUsernames, "trainerUsernames");
        Trainee trainee = findWithTrainers(username);
        Set<String> requested = new HashSet<>(trainerUsernames);
        List<Trainer> trainers = trainerDao.findByUsernames(requested);
        requireAllFound(requested, trainers);
        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(trainers);
        log.info("Trainee trainers updated: username={}, trainers={}", username, requested);
        return trainers;
    }

    private List<TrainerWorkloadEvent> cancelledTrainings(Trainee trainee) {
        LocalDate today = LocalDate.now(clock);
        return trainee.getTrainings().stream()
                .filter(training -> !training.getTrainingDate().isBefore(today))
                .map(training -> TrainerWorkloadEvent.of(training, ActionType.DELETE))
                .toList();
    }

    private Trainee findWithTrainers(String username) {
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
