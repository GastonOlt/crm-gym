package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import com.crm.gym.support.JpaDaoTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.crm.gym.support.TestEntities.YOGA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaTrainingTypeDaoTest extends JpaDaoTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findAllShouldReturnPreloadedTrainingTypesOrderedById() {
        List<String> names = trainingTypeDao.findAll().stream().map(TrainingType::getTrainingTypeName).toList();

        assertEquals(List.of("Fitness", "Yoga", "Zumba", "Stretching", "Resistance"), names);
    }

    @Test
    void findByIdShouldReturnTrainingType() {
        Long yogaId = trainingType(YOGA).getId();

        assertEquals(YOGA, trainingTypeDao.findById(yogaId).map(TrainingType::getTrainingTypeName).orElseThrow());
    }

    @Test
    void findByIdShouldReturnEmptyWhenIdIsUnknown() {
        assertTrue(trainingTypeDao.findById(999L).isEmpty());
    }
}
