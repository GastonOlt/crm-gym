package com.crm.gym.web.mapper;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.TrainingType;
import com.crm.gym.model.User;
import com.crm.gym.web.dto.request.TrainerRegistrationRequest;
import com.crm.gym.web.dto.request.UpdateTrainerRequest;
import com.crm.gym.web.dto.response.CredentialsResponse;
import com.crm.gym.web.dto.response.TraineeSummaryResponse;
import com.crm.gym.web.dto.response.TrainerProfileResponse;
import com.crm.gym.web.dto.response.TrainerSummaryResponse;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Component
public class TrainerMapper {

    private final TrainingTypeMapper trainingTypeMapper;

    public TrainerMapper(TrainingTypeMapper trainingTypeMapper) {
        this.trainingTypeMapper = trainingTypeMapper;
    }

    public Trainer toEntity(TrainerRegistrationRequest request) {
        return trainer(new User(request.firstName(), request.lastName()), request.specializationId());
    }

    public Trainer toEntity(UpdateTrainerRequest request) {
        User user = new User(request.firstName(), request.lastName());
        user.setActive(request.isActive());
        return trainer(user, request.specializationId());
    }

    public CredentialsResponse toCredentials(Trainer trainer) {
        return new CredentialsResponse(trainer.getUser().getUsername(), trainer.getUser().getPassword());
    }

    public TrainerProfileResponse toProfile(Trainer trainer) {
        User user = trainer.getUser();
        List<TraineeSummaryResponse> trainees = trainer.getTrainees().stream()
                .map(TrainerMapper::toTraineeSummary)
                .sorted(Comparator.comparing(TraineeSummaryResponse::username))
                .toList();
        return new TrainerProfileResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                trainingTypeMapper.toResponse(trainer.getSpecialization()), user.isActive(), trainees);
    }

    public TrainerSummaryResponse toSummary(Trainer trainer) {
        User user = trainer.getUser();
        return new TrainerSummaryResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                trainingTypeMapper.toResponse(trainer.getSpecialization()));
    }

    public List<TrainerSummaryResponse> toSummaries(Collection<Trainer> trainers) {
        return trainers.stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(TrainerSummaryResponse::username))
                .toList();
    }

    private static Trainer trainer(User user, Long specializationId) {
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(specializationId == null ? null : TrainingType.reference(specializationId));
        return trainer;
    }

    private static TraineeSummaryResponse toTraineeSummary(Trainee trainee) {
        User user = trainee.getUser();
        return new TraineeSummaryResponse(user.getUsername(), user.getFirstName(), user.getLastName());
    }
}
