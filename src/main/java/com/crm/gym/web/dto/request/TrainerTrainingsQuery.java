package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record TrainerTrainingsQuery(
        @Parameter(description = "Trainings on or after this date (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
        @Parameter(description = "Trainings on or before this date (yyyy-MM-dd)")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
        @Parameter(description = "Trainee username") String traineeName) {

    @Schema(hidden = true)
    @AssertTrue(message = "periodFrom must not be after periodTo")
    public boolean isValidPeriod() {
        return Periods.isValid(periodFrom, periodTo);
    }
}
