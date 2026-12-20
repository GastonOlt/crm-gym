package com.crm.gym.workload;

import com.crm.gym.model.Training;
import com.crm.gym.model.User;

import java.time.LocalDate;

public record TrainerWorkloadEvent(String trainerUsername, String trainerFirstName, String trainerLastName,
                                   boolean trainerActive, LocalDate trainingDate, int trainingDuration,
                                   ActionType actionType) {

    public static TrainerWorkloadEvent of(Training training, ActionType actionType) {
        User trainer = training.getTrainer().getUser();
        return new TrainerWorkloadEvent(trainer.getUsername(), trainer.getFirstName(), trainer.getLastName(),
                trainer.isActive(), training.getTrainingDate(), training.getTrainingDuration(), actionType);
    }
}
