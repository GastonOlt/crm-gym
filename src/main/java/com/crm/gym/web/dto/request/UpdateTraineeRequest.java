package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Trainee profile data. The username is taken from the path and cannot be changed")
public record UpdateTraineeRequest(
        @Schema(example = "Johnny") @NotBlank @Size(max = 50) String firstName,
        @Schema(example = "Smith") @NotBlank @Size(max = 50) String lastName,
        @Schema(example = "1998-03-21") @Past LocalDate dateOfBirth,
        @Schema(example = "742 Evergreen Terrace") @Size(max = 255) String address,
        @Schema(example = "true") @NotNull Boolean isActive) {
}
