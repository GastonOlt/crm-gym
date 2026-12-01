package com.crm.gym.dto;

import java.time.LocalDate;

public record TrainerTrainingCriteria(LocalDate fromDate, LocalDate toDate, String traineeUsername) {
}
