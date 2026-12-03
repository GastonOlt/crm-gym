package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Trainee profile")
public record TraineeProfileResponse(
        @Schema(example = "John.Smith") String username,
        @Schema(example = "John") String firstName,
        @Schema(example = "Smith") String lastName,
        @Schema(example = "1998-03-21") LocalDate dateOfBirth,
        @Schema(example = "742 Evergreen Terrace") String address,
        @Schema(example = "true") boolean isActive,
        List<TrainerSummaryResponse> trainers) {
}
