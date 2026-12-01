package com.crm.gym.service.credentials;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class UsernameGenerator {

    private static final Logger log = LoggerFactory.getLogger(UsernameGenerator.class);
    private static final String SEPARATOR = ".";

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

    public String generate(String firstName, String lastName) {
        String baseUsername = firstName.trim() + SEPARATOR + lastName.trim();
        Set<String> takenUsernames = findTakenUsernamesStartingWith(baseUsername);
        String username = takenUsernames.contains(baseUsername)
                ? appendFirstFreeSerial(baseUsername, takenUsernames)
                : baseUsername;
        log.debug("Generated username {}", username);
        return username;
    }

    private Set<String> findTakenUsernamesStartingWith(String prefix) {
        return Stream.<User>concat(traineeDao.findAll().stream(), trainerDao.findAll().stream())
                .map(User::getUsername)
                .filter(username -> username != null && username.startsWith(prefix))
                .collect(Collectors.toSet());
    }

    private static String appendFirstFreeSerial(String baseUsername, Set<String> takenUsernames) {
        int serial = 1;
        while (takenUsernames.contains(baseUsername + serial)) {
            serial++;
        }
        return baseUsername + serial;
    }
}
