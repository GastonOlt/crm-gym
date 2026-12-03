package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "New training. Its type is the specialization of the trainer")
public record AddTrainingRequest(
        @Schema(example = "John.Smith") @NotBlank String traineeUsername,
        @Schema(example = "Maria.Lopez") @NotBlank String trainerUsername,
        @Schema(example = "Morning Yoga") @NotBlank @Size(max = 100) String trainingName,
        @Schema(example = "2026-12-15") @NotNull LocalDate trainingDate,
        @Schema(description = "Duration in minutes", example = "60") @NotNull @Positive Integer trainingDuration) {
}
