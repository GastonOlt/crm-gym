package com.crm.gym.dto;

import java.time.LocalDate;

public record TraineeTrainingCriteria(LocalDate fromDate, LocalDate toDate, String trainerUsername,
                                      String trainingTypeName) {
}
