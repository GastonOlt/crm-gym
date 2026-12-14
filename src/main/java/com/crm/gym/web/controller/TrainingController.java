package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.service.TrainingService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.request.AddTrainingRequest;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.mapper.TrainingMapper;
import com.crm.gym.web.security.AuthorizationInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.TRAININGS)
@Tag(name = "Trainings", description = "Trainings can only be created: there is no update or delete")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingMapper trainingMapper;

    public TrainingController(TrainingService trainingService, TrainingMapper trainingMapper) {
        this.trainingService = trainingService;
        this.trainingMapper = trainingMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a training",
            description = "Called by the trainee or the trainer of the training. The training type is the "
                    + "trainer specialization and the trainer is added to the trainee's trainers")
    @ApiResponse(responseCode = "201", description = "Training created")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "The user is neither the trainee nor the trainer",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Trainee or trainer is not active",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void addTraining(@Valid @RequestBody AddTrainingRequest request,
                            @Parameter(hidden = true) @RequestAttribute(AuthorizationInterceptor.AUTHENTICATED_USER)
                            AuthenticatedUser user) {
        requireParticipant(user, request);
        trainingService.create(request.traineeUsername(), request.trainerUsername(),
                trainingMapper.toEntity(request));
    }

    private static void requireParticipant(AuthenticatedUser user, AddTrainingRequest request) {
        if (!user.username().equals(request.traineeUsername()) && !user.username().equals(request.trainerUsername())) {
            throw new AccessDeniedException("Access denied: only the trainee or the trainer can add the training");
        }
    }
}
