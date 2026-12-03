package com.crm.gym.web.controller;

import com.crm.gym.service.TrainingTypeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.crm.gym.support.TestEntities.FITNESS;
import static com.crm.gym.support.TestEntities.YOGA;
import static com.crm.gym.support.TestEntities.trainingType;
import static com.crm.gym.web.controller.ControllerTestSupport.TRAINING_TYPE_MAPPER;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingTypeControllerTest {

    @Mock
    private TrainingTypeService trainingTypeService;

    @Test
    void getTrainingTypesShouldReturnIdAndName() throws Exception {
        when(trainingTypeService.findAll()).thenReturn(List.of(trainingType(1L, FITNESS), trainingType(2L, YOGA)));

        ControllerTestSupport.mockMvc(new TrainingTypeController(trainingTypeService, TRAINING_TYPE_MAPPER))
                .perform(get("/api/v1/training-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].trainingTypeId").value(2))
                .andExpect(jsonPath("$[1].trainingType").value(YOGA));
    }
}
