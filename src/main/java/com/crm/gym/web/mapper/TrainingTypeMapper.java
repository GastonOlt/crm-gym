package com.crm.gym.web.mapper;

import com.crm.gym.model.TrainingType;
import com.crm.gym.web.dto.response.TrainingTypeResponse;
import org.springframework.stereotype.Component;

@Component
public class TrainingTypeMapper {

    public TrainingTypeResponse toResponse(TrainingType trainingType) {
        return new TrainingTypeResponse(trainingType.getId(), trainingType.getTrainingTypeName());
    }
}
