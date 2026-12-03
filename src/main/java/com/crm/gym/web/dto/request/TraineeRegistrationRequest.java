package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Trainee registration data")
public record TraineeRegistrationRequest(
        @Schema(example = "John") @NotBlank @Size(max = 50) String firstName,
        @Schema(example = "Smith") @NotBlank @Size(max = 50) String lastName,
        @Schema(example = "1998-03-21") @Past LocalDate dateOfBirth,
        @Schema(example = "742 Evergreen Terrace") @Size(max = 255) String address) {
}
