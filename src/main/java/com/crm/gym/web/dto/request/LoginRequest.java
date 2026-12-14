package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login credentials")
public record LoginRequest(
        @Schema(example = "John.Smith") @NotBlank String username,
        @Schema(example = "aB3dE5fG7h") @NotBlank String password) {

    @Override
    public String toString() {
        return "LoginRequest{username='" + username + "'}";
    }
}
