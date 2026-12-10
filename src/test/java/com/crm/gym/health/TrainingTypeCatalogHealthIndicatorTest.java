package com.crm.gym.health;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;

import java.util.List;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainingType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeCatalogHealthIndicatorTest {

    @Mock
    private TrainingTypeDao trainingTypeDao;

    private TrainingTypeCatalogHealthIndicator indicator;

    @BeforeEach
    void setUp() {
        indicator = new TrainingTypeCatalogHealthIndicator(trainingTypeDao);
    }

    @Test
    void healthShouldBeUpWithCountWhenCatalogHasTrainingTypes() {
        List<TrainingType> types = List.of(trainingType(1L, FITNESS), trainingType(2L, YOGA));
        when(trainingTypeDao.findAll()).thenReturn(types);

        Health health = indicator.health();

        assertEquals(Status.UP, health.getStatus());
        assertEquals(2, health.getDetails().get("trainingTypes"));
    }

    @Test
    void healthShouldBeDownWhenCatalogIsEmpty() {
        when(trainingTypeDao.findAll()).thenReturn(List.of());

        Health health = indicator.health();

        assertEquals(Status.DOWN, health.getStatus());
        assertEquals(0, health.getDetails().get("trainingTypes"));
    }
}
