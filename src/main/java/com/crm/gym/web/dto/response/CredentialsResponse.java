package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Generated credentials of the new profile")
public record CredentialsResponse(
        @Schema(example = "John.Smith") String username,
        @Schema(example = "aB3dE5fG7h") String password) {

    @Override
    public String toString() {
        return "CredentialsResponse{username='" + username + "'}";
    }
}
