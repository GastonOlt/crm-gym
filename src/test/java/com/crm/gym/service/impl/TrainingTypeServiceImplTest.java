package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainingType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceImplTest {

    @Mock
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findAllShouldReturnEveryTrainingType() {
        List<TrainingType> trainingTypes = List.of(trainingType(2L, YOGA));
        when(trainingTypeDao.findAll()).thenReturn(trainingTypes);
        TrainingTypeServiceImpl trainingTypeService = new TrainingTypeServiceImpl();
        trainingTypeService.setTrainingTypeDao(trainingTypeDao);

        assertEquals(trainingTypes, trainingTypeService.findAll());
    }
}
