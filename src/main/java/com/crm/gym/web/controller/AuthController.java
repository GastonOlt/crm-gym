package com.crm.gym.web.controller;

import com.crm.gym.dto.AuthenticatedUser;
import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AccessDeniedException;
import com.crm.gym.service.AuthenticationService;
import com.crm.gym.service.UserService;
import com.crm.gym.web.config.ApiPaths;
import com.crm.gym.web.config.OpenApiConfig;
import com.crm.gym.web.dto.request.ChangePasswordRequest;
import com.crm.gym.web.dto.request.LoginRequest;
import com.crm.gym.web.dto.response.ErrorResponse;
import com.crm.gym.web.dto.response.TokenResponse;
import com.crm.gym.web.security.AuthorizationInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@Tag(name = "Authentication", description = "Login, logout and password change for trainees and trainers")
@ApiResponse(responseCode = "400", description = "Invalid request",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
@ApiResponse(responseCode = "401", description = "Invalid credentials or token",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    public AuthController(AuthenticationService authenticationService, UserService userService) {
        this.authenticationService = authenticationService;
        this.userService = userService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Login", description = "Checks the username and password and returns a JWT. "
            + "After 3 failed attempts the user is blocked for 5 minutes")
    @ApiResponse(responseCode = "200", description = "Valid credentials")
    @ApiResponse(responseCode = "423", description = "User temporarily blocked after too many failed logins",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return new TokenResponse(authenticationService.login(new Credentials(request.username(), request.password())));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.OK)
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @Operation(summary = "Change login password",
            description = "Checks the old password of the authenticated user, then sets the new password")
    @ApiResponse(responseCode = "200", description = "Password changed")
    @ApiResponse(responseCode = "403", description = "The username is not the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request,
                               @Parameter(hidden = true) @RequestAttribute(AuthorizationInterceptor.AUTHENTICATED_USER)
                               AuthenticatedUser user) {
        if (!user.username().equals(request.username())) {
            throw new AccessDeniedException("Access denied: a user can only change its own password");
        }
        userService.changePassword(new Credentials(request.username(), request.oldPassword()), request.newPassword());
    }
}
