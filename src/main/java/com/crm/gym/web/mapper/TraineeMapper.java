package com.crm.gym.web.mapper;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.User;
import com.crm.gym.web.dto.request.TraineeRegistrationRequest;
import com.crm.gym.web.dto.request.UpdateTraineeRequest;
import com.crm.gym.web.dto.response.CredentialsResponse;
import com.crm.gym.web.dto.response.TraineeProfileResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TraineeMapper {

    private final TrainerMapper trainerMapper;

    public TraineeMapper(TrainerMapper trainerMapper) {
        this.trainerMapper = trainerMapper;
    }

    public Trainee toEntity(TraineeRegistrationRequest request) {
        return trainee(new User(request.firstName(), request.lastName()), request.dateOfBirth(), request.address());
    }

    public Trainee toEntity(UpdateTraineeRequest request) {
        User user = new User(request.firstName(), request.lastName());
        user.setActive(request.isActive());
        return trainee(user, request.dateOfBirth(), request.address());
    }

    public CredentialsResponse toCredentials(Trainee trainee) {
        return new CredentialsResponse(trainee.getUser().getUsername(), trainee.getUser().getPassword());
    }

    public TraineeProfileResponse toProfile(Trainee trainee) {
        User user = trainee.getUser();
        return new TraineeProfileResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                trainee.getDateOfBirth(), trainee.getAddress(), user.isActive(),
                trainerMapper.toSummaries(trainee.getTrainers()));
    }

    private static Trainee trainee(User user, LocalDate dateOfBirth, String address) {
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return trainee;
    }
}
