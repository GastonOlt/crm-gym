package com.crm.gym.health;

import com.crm.gym.dao.TrainingTypeDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class TrainingTypeCatalogHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(TrainingTypeCatalogHealthIndicator.class);

    private final TrainingTypeDao trainingTypeDao;

    public TrainingTypeCatalogHealthIndicator(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    public Health health() {
        int trainingTypes = trainingTypeDao.findAll().size();
        if (trainingTypes == 0) {
            log.warn("Training type catalog health check failed: no training types loaded");
            return Health.down().withDetail("trainingTypes", 0).build();
        }
        log.debug("Training type catalog health check passed: trainingTypes={}", trainingTypes);
        return Health.up().withDetail("trainingTypes", trainingTypes).build();
    }
}
