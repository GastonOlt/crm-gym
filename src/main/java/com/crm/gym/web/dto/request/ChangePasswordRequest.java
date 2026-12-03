package com.crm.gym.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Password change data")
public record ChangePasswordRequest(
        @Schema(example = "John.Smith") @NotBlank String username,
        @Schema(example = "aB3dE5fG7h") @NotBlank String oldPassword,
        @Schema(example = "N3wPassword") @NotBlank @Size(min = 6, max = 50) String newPassword) {

    @Override
    public String toString() {
        return "ChangePasswordRequest{username='" + username + "'}";
    }
}
