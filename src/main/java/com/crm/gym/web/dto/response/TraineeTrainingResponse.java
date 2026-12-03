package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Training of a trainee")
public record TraineeTrainingResponse(
        @Schema(example = "Morning Yoga") String trainingName,
        @Schema(example = "2026-12-15") LocalDate trainingDate,
        @Schema(example = "Yoga") String trainingType,
        @Schema(description = "Duration in minutes", example = "60") Integer trainingDuration,
        @Schema(description = "Trainer username", example = "Maria.Lopez") String trainerName) {
}
