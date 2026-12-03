package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Trainer profile data. The username is taken from the path and cannot be changed")
public record UpdateTrainerRequest(
        @Schema(example = "Maria Jose") @NotBlank @Size(max = 50) String firstName,
        @Schema(example = "Lopez") @NotBlank @Size(max = 50) String lastName,
        @Schema(description = "Read only: when sent it must be the current specialization id", example = "2")
        Long specializationId,
        @Schema(example = "true") @NotNull Boolean isActive) {
}
