package com.crm.gym.config;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class StorageConfig {

    public static final String TRAINEE_STORAGE = "traineeStorage";
    public static final String TRAINER_STORAGE = "trainerStorage";
    public static final String TRAINING_STORAGE = "trainingStorage";

    @Bean(TRAINEE_STORAGE)
    public Map<Long, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(TRAINER_STORAGE)
    public Map<Long, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(TRAINING_STORAGE)
    public Map<Long, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }
}
