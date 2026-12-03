package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Trainer of a trainee")
public record TrainerSummaryResponse(
        @Schema(example = "Maria.Lopez") String username,
        @Schema(example = "Maria") String firstName,
        @Schema(example = "Lopez") String lastName,
        TrainingTypeResponse specialization) {
}
