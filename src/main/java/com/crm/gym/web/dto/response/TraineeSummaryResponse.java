package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Trainee of a trainer")
public record TraineeSummaryResponse(
        @Schema(example = "John.Smith") String username,
        @Schema(example = "John") String firstName,
        @Schema(example = "Smith") String lastName) {
}
