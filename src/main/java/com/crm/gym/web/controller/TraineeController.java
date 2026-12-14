package com.crm.gym.web.controller;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.service.TraineeService;
import com.crm.gym.service.TrainingService;
import com.crm.gym.service.UserService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.request.ActiveStatusRequest;
import com.crm.gym.web.dto.request.TraineeRegistrationRequest;
import com.crm.gym.web.dto.request.TraineeTrainingsQuery;
import com.crm.gym.web.dto.request.UpdateTraineeRequest;
import com.crm.gym.web.dto.request.UpdateTraineeTrainersRequest;
import com.crm.gym.web.dto.response.CredentialsResponse;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.dto.response.TraineeProfileResponse;
import com.crm.gym.web.dto.response.TraineeTrainingResponse;
import com.crm.gym.web.dto.response.TrainerSummaryResponse;
import com.crm.gym.web.mapper.TraineeMapper;
import com.crm.gym.web.mapper.TrainerMapper;
import com.crm.gym.web.mapper.TrainingMapper;
import com.crm.gym.web.security.RequiredRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.TRAINEES)
@RequiredRole(UserRole.TRAINEE)
@Tag(name = "Trainees", description = "Trainee registration, profile, trainers and trainings")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@ApiResponse(responseCode = "400", description = "Invalid request",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "403", description = "Not a trainee or not the owner of the profile",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "404", description = "Trainee or trainer not found",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainingService trainingService;
    private final UserService userService;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final TrainingMapper trainingMapper;
    private final JwtTokenService jwtTokenService;

    public TraineeController(TraineeService traineeService, TrainingService trainingService, UserService userService,
                             TraineeMapper traineeMapper, TrainerMapper trainerMapper, TrainingMapper trainingMapper,
                             JwtTokenService jwtTokenService) {
        this.traineeService = traineeService;
        this.trainingService = trainingService;
        this.userService = userService;
        this.traineeMapper = traineeMapper;
        this.trainerMapper = trainerMapper;
        this.trainingMapper = trainingMapper;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Register a trainee",
            description = "Creates an active trainee and returns the generated username and password with a JWT")
    @ApiResponse(responseCode = "201", description = "Trainee registered")
    public ResponseEntity<CredentialsResponse> register(@Valid @RequestBody TraineeRegistrationRequest request) {
        Credentials credentials = traineeService.create(traineeMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{username}")
                .buildAndExpand(credentials.username()).toUri();
        String token = jwtTokenService.issue(credentials.username(), UserRole.TRAINEE);
        return ResponseEntity.created(location).body(CredentialsResponse.of(credentials, token));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get a trainee profile", description = "Returns the profile with the trainee's trainers")
    @ApiResponse(responseCode = "200", description = "Trainee profile")
    public TraineeProfileResponse getProfile(@Parameter(description = "Trainee username") @PathVariable String username) {
        return traineeMapper.toProfile(traineeService.getProfile(username));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update a trainee profile",
            description = "Replaces the profile data. The username cannot be changed")
    @ApiResponse(responseCode = "200", description = "Updated trainee profile")
    public TraineeProfileResponse updateProfile(@Parameter(description = "Trainee username") @PathVariable String username,
                                                @Valid @RequestBody UpdateTraineeRequest request) {
        return traineeMapper.toProfile(traineeService.update(username, traineeMapper.toEntity(request)));
    }

    @DeleteMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete a trainee profile",
            description = "Hard delete of the trainee, its user and all its trainings")
    @ApiResponse(responseCode = "200", description = "Trainee deleted")
    public void deleteProfile(@Parameter(description = "Trainee username") @PathVariable String username) {
        traineeService.delete(username);
    }

    @PatchMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate a trainee",
            description = "Not idempotent: requesting the status the trainee already has returns 409")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "409", description = "The trainee already has the requested status",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void changeActiveStatus(@Parameter(description = "Trainee username") @PathVariable String username,
                                   @Valid @RequestBody ActiveStatusRequest request) {
        userService.changeActiveStatus(username, request.isActive());
    }

    @GetMapping("/{username}/unassigned-trainers")
    @Operation(summary = "Get active trainers not assigned to the trainee")
    @ApiResponse(responseCode = "200", description = "Active trainers not assigned to the trainee")
    public List<TrainerSummaryResponse> getUnassignedTrainers(
            @Parameter(description = "Trainee username") @PathVariable String username) {
        return trainerMapper.toSummaries(traineeService.getUnassignedTrainers(username));
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update the trainee's trainers list",
            description = "Replaces the trainers of the trainee with the given ones")
    @ApiResponse(responseCode = "200", description = "New trainers list of the trainee")
    public List<TrainerSummaryResponse> updateTrainers(
            @Parameter(description = "Trainee username") @PathVariable String username,
            @Valid @RequestBody UpdateTraineeTrainersRequest request) {
        List<String> trainerUsernames = request.trainers().stream()
                .map(UpdateTraineeTrainersRequest.TrainerReference::username)
                .toList();
        return trainerMapper.toSummaries(traineeService.updateTrainers(username, trainerUsernames));
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainee's trainings", description = "All filters are optional")
    @ApiResponse(responseCode = "200", description = "Trainings matching the filters, ordered by date")
    public List<TraineeTrainingResponse> getTrainings(
            @Parameter(description = "Trainee username") @PathVariable String username,
            @Valid @ParameterObject TraineeTrainingsQuery query) {
        return trainingService.getTraineeTrainings(username, trainingMapper.toCriteria(query)).stream()
                .map(trainingMapper::toTraineeTraining)
                .toList();
    }
}
