package com.crm.gym.web.controller;

import com.crm.gym.web.exception.GlobalExceptionHandler;
import com.crm.gym.web.mapper.TraineeMapper;
import com.crm.gym.web.mapper.TrainerMapper;
import com.crm.gym.web.mapper.TrainingMapper;
import com.crm.gym.web.mapper.TrainingTypeMapper;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

final class ControllerTestSupport {

    static final TrainingTypeMapper TRAINING_TYPE_MAPPER = new TrainingTypeMapper();
    static final TrainerMapper TRAINER_MAPPER = new TrainerMapper(TRAINING_TYPE_MAPPER);
    static final TraineeMapper TRAINEE_MAPPER = new TraineeMapper(TRAINER_MAPPER);
    static final TrainingMapper TRAINING_MAPPER = new TrainingMapper();

    private ControllerTestSupport() {
    }

    static MockMvc mockMvc(Object controller) {
        return MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }
}
