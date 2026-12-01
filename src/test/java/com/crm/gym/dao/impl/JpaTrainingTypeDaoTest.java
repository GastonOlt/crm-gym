package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import com.crm.gym.support.JpaDaoTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.crm.gym.support.TestEntities.YOGA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaTrainingTypeDaoTest extends JpaDaoTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findByNameShouldReturnPreloadedTrainingType() {
        assertEquals(YOGA, trainingTypeDao.findByName(YOGA).map(TrainingType::getTrainingTypeName).orElseThrow());
    }

    @Test
    void findByNameShouldReturnEmptyWhenTypeIsUnknown() {
        assertTrue(trainingTypeDao.findByName("Pilates").isEmpty());
    }

    @Test
    void trainingTypesShouldBePreloadedAsConstantList() {
        assertEquals(5, count(TrainingType.class));
    }
}
