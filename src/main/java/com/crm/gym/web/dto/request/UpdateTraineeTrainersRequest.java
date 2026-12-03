package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Trainers that replace the current trainers list of the trainee")
public record UpdateTraineeTrainersRequest(@NotNull List<@NotNull @Valid TrainerReference> trainers) {

    public record TrainerReference(@Schema(example = "Maria.Lopez") @NotBlank String username) {
    }
}
