package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.service.UserService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.request.ChangePasswordRequest;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.security.AuthenticationInterceptor;
import com.crm.gym.web.security.PublicEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@Tag(name = "Authentication", description = "Login and password change for trainees and trainers")
@ApiResponse(responseCode = "401", description = "Invalid username or password",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH)
    @Operation(summary = "Login", description = "Checks the username and password sent with Basic authentication")
    @ApiResponse(responseCode = "200", description = "Valid credentials")
    public void login(@Parameter(hidden = true) @RequestAttribute(AuthenticationInterceptor.AUTHENTICATED_USER)
                      AuthenticatedUser user) {
        log.info("User logged in: username={}, role={}", user.username(), user.role());
    }

    @PublicEndpoint
    @PutMapping("/password")
    @ResponseStatus(HttpStatus.OK)
    @SecurityRequirements
    @Operation(summary = "Change login password",
            description = "Authenticates with the username and the old password, then sets the new password")
    @ApiResponse(responseCode = "200", description = "Password changed")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(new Credentials(request.username(), request.oldPassword()), request.newPassword());
    }
}
