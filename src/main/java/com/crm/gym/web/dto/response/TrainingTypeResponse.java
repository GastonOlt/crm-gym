package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Training type")
public record TrainingTypeResponse(
        @Schema(example = "2") Long trainingTypeId,
        @Schema(example = "Yoga") String trainingType) {
}
