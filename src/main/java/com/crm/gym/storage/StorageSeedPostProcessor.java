package com.crm.gym.storage;

import com.crm.gym.config.StorageConfig;
import com.crm.gym.exception.StorageInitializationException;
import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class StorageSeedPostProcessor implements BeanPostProcessor {

    private static final Logger log = LoggerFactory.getLogger(StorageSeedPostProcessor.class);

    private final SeedData seedData;

    public StorageSeedPostProcessor(@Value("${storage.seed-file}") Resource seedFile) {
        this.seedData = readSeedFile(seedFile);
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        switch (beanName) {
            case StorageConfig.TRAINEE_STORAGE -> fill(bean, beanName, seedData.trainees(), Trainee::getUserId);
            case StorageConfig.TRAINER_STORAGE -> fill(bean, beanName, seedData.trainers(), Trainer::getUserId);
            case StorageConfig.TRAINING_STORAGE -> fill(bean, beanName, seedData.trainings(), Training::getTrainingId);
        }
        return bean;
    }

    private static SeedData readSeedFile(Resource seedFile) {
        if (!seedFile.exists()) {
            log.warn("Seed file {} not found, storages will start empty", seedFile.getDescription());
            return SeedData.EMPTY;
        }
        try (InputStream content = seedFile.getInputStream()) {
            SeedData data = JsonMapper.builder().build().readValue(content, SeedData.class);
            log.info("Seed file {} loaded: {} trainees, {} trainers, {} trainings",
                    seedFile.getDescription(), data.trainees().size(), data.trainers().size(), data.trainings().size());
            return data;
        } catch (IOException | JacksonException e) {
            throw new StorageInitializationException("Cannot read seed file " + seedFile.getDescription(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void fill(Object storage, String storageName, List<T> records, Function<T, Long> idOf) {
        Map<Long, T> recordsById = records.stream().collect(Collectors.toMap(idOf, Function.identity()));
        ((Map<Long, T>) storage).putAll(recordsById);
        log.info("Seeded storage '{}' with {} records", storageName, records.size());
    }

    record SeedData(List<Trainee> trainees, List<Trainer> trainers, List<Training> trainings) {

        static final SeedData EMPTY = new SeedData(List.of(), List.of(), List.of());

        SeedData {
            trainees = immutableOrEmpty(trainees);
            trainers = immutableOrEmpty(trainers);
            trainings = immutableOrEmpty(trainings);
        }

        private static <T> List<T> immutableOrEmpty(List<T> records) {
            return List.copyOf(Objects.requireNonNullElse(records, List.of()));
        }
    }
}
