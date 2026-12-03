package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Requested status. Requesting the current status is rejected (not idempotent)")
public record ActiveStatusRequest(@Schema(example = "false") @NotNull Boolean isActive) {
}
