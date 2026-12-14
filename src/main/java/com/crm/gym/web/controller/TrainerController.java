package com.crm.gym.web.controller;

import com.crm.gym.dto.Credentials;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.service.TrainerService;
import com.crm.gym.service.TrainingService;
import com.crm.gym.service.UserService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.request.ActiveStatusRequest;
import com.crm.gym.web.dto.request.TrainerRegistrationRequest;
import com.crm.gym.web.dto.request.TrainerTrainingsQuery;
import com.crm.gym.web.dto.request.UpdateTrainerRequest;
import com.crm.gym.web.dto.response.CredentialsResponse;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.dto.response.TrainerProfileResponse;
import com.crm.gym.web.dto.response.TrainerTrainingResponse;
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
@RequestMapping(ApiPaths.TRAINERS)
@RequiredRole(UserRole.TRAINER)
@Tag(name = "Trainers", description = "Trainer registration, profile and trainings")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@ApiResponse(responseCode = "400", description = "Invalid request",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "401", description = "Missing, invalid or expired token",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "403", description = "Not a trainer or not the owner of the profile",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "404", description = "Trainer or training type not found",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final UserService userService;
    private final TrainerMapper trainerMapper;
    private final TrainingMapper trainingMapper;
    private final JwtTokenService jwtTokenService;

    public TrainerController(TrainerService trainerService, TrainingService trainingService, UserService userService,
                             TrainerMapper trainerMapper, TrainingMapper trainingMapper,
                             JwtTokenService jwtTokenService) {
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.userService = userService;
        this.trainerMapper = trainerMapper;
        this.trainingMapper = trainingMapper;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Register a trainer",
            description = "Creates an active trainer and returns the generated username and password with a JWT")
    @ApiResponse(responseCode = "201", description = "Trainer registered")
    public ResponseEntity<CredentialsResponse> register(@Valid @RequestBody TrainerRegistrationRequest request) {
        Credentials credentials = trainerService.create(trainerMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{username}")
                .buildAndExpand(credentials.username()).toUri();
        String token = jwtTokenService.issue(credentials.username(), UserRole.TRAINER);
        return ResponseEntity.created(location).body(CredentialsResponse.of(credentials, token));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get a trainer profile", description = "Returns the profile with the trainer's trainees")
    @ApiResponse(responseCode = "200", description = "Trainer profile")
    public TrainerProfileResponse getProfile(@Parameter(description = "Trainer username") @PathVariable String username) {
        return trainerMapper.toProfile(trainerService.getProfile(username));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update a trainer profile",
            description = "Replaces the profile data. The username and the specialization cannot be changed")
    @ApiResponse(responseCode = "200", description = "Updated trainer profile")
    public TrainerProfileResponse updateProfile(@Parameter(description = "Trainer username") @PathVariable String username,
                                                @Valid @RequestBody UpdateTrainerRequest request) {
        return trainerMapper.toProfile(trainerService.update(username, trainerMapper.toEntity(request)));
    }

    @PatchMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate a trainer",
            description = "Not idempotent: requesting the status the trainer already has returns 409")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "409", description = "The trainer already has the requested status",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void changeActiveStatus(@Parameter(description = "Trainer username") @PathVariable String username,
                                   @Valid @RequestBody ActiveStatusRequest request) {
        userService.changeActiveStatus(username, request.isActive());
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainer's trainings", description = "All filters are optional")
    @ApiResponse(responseCode = "200", description = "Trainings matching the filters, ordered by date")
    public List<TrainerTrainingResponse> getTrainings(
            @Parameter(description = "Trainer username") @PathVariable String username,
            @Valid @ParameterObject TrainerTrainingsQuery query) {
        return trainingService.getTrainerTrainings(username, trainingMapper.toCriteria(query)).stream()
                .map(trainingMapper::toTrainerTraining)
                .toList();
    }
}
