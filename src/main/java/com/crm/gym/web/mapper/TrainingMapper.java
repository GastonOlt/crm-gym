package com.crm.gym.web.mapper;

import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Training;
import com.crm.gym.web.dto.request.AddTrainingRequest;
import com.crm.gym.web.dto.request.TraineeTrainingsQuery;
import com.crm.gym.web.dto.request.TrainerTrainingsQuery;
import com.crm.gym.web.dto.response.TraineeTrainingResponse;
import com.crm.gym.web.dto.response.TrainerTrainingResponse;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {

    public Training toEntity(AddTrainingRequest request) {
        Training training = new Training();
        training.setTrainingName(request.trainingName());
        training.setTrainingDate(request.trainingDate());
        training.setTrainingDuration(request.trainingDuration());
        return training;
    }

    public TraineeTrainingCriteria toCriteria(TraineeTrainingsQuery query) {
        return new TraineeTrainingCriteria(query.periodFrom(), query.periodTo(), blankToNull(query.trainerName()),
                blankToNull(query.trainingType()));
    }

    public TrainerTrainingCriteria toCriteria(TrainerTrainingsQuery query) {
        return new TrainerTrainingCriteria(query.periodFrom(), query.periodTo(), blankToNull(query.traineeName()));
    }

    public TraineeTrainingResponse toTraineeTraining(Training training) {
        return new TraineeTrainingResponse(training.getTrainingName(), training.getTrainingDate(),
                training.getTrainingType().getTrainingTypeName(), training.getTrainingDuration(),
                training.getTrainer().getUser().getUsername());
    }

    public TrainerTrainingResponse toTrainerTraining(Training training) {
        return new TrainerTrainingResponse(training.getTrainingName(), training.getTrainingDate(),
                training.getTrainingType().getTrainingTypeName(), training.getTrainingDuration(),
                training.getTrainee().getUser().getUsername());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
