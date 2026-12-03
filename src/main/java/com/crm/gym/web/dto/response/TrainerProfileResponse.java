package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Trainer profile")
public record TrainerProfileResponse(
        @Schema(example = "Maria.Lopez") String username,
        @Schema(example = "Maria") String firstName,
        @Schema(example = "Lopez") String lastName,
        TrainingTypeResponse specialization,
        @Schema(example = "true") boolean isActive,
        List<TraineeSummaryResponse> trainees) {
}
