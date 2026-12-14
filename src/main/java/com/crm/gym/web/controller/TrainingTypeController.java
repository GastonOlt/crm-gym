package com.crm.gym.web.controller;

import com.crm.gym.service.TrainingTypeService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.dto.response.TrainingTypeResponse;
import com.crm.gym.web.mapper.TrainingTypeMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.TRAINING_TYPES)
@Tag(name = "Training types", description = "Constant list of training types: read only")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class TrainingTypeController {

    private final TrainingTypeService trainingTypeService;
    private final TrainingTypeMapper trainingTypeMapper;

    public TrainingTypeController(TrainingTypeService trainingTypeService, TrainingTypeMapper trainingTypeMapper) {
        this.trainingTypeService = trainingTypeService;
        this.trainingTypeMapper = trainingTypeMapper;
    }

    @GetMapping
    @Operation(summary = "Get the training types")
    @ApiResponse(responseCode = "200", description = "All training types")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<TrainingTypeResponse> getTrainingTypes() {
        return trainingTypeService.findAll().stream().map(trainingTypeMapper::toResponse).toList();
    }
}
