package com.crm.gym.workload.client;

import com.crm.gym.workload.ActionType;
import com.crm.gym.workload.TrainerWorkloadEvent;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record TrainerWorkloadRequest(String username, String firstName, String lastName,
                                     @JsonProperty("isActive") boolean isActive, LocalDate trainingDate,
                                     int trainingDuration, ActionType actionType) {

    public static TrainerWorkloadRequest from(TrainerWorkloadEvent event) {
        return new TrainerWorkloadRequest(event.trainerUsername(), event.trainerFirstName(),
                event.trainerLastName(), event.trainerActive(), event.trainingDate(), event.trainingDuration(),
                event.actionType());
    }
}
