package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Trainer registration data")
public record TrainerRegistrationRequest(
        @Schema(example = "Maria") @NotBlank @Size(max = 50) String firstName,
        @Schema(example = "Lopez") @NotBlank @Size(max = 50) String lastName,
        @Schema(description = "Training type id (see GET /api/v1/training-types)", example = "2")
        @NotNull @Positive Long specializationId) {
}
