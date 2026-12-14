package com.crm.gym.web.dto.response;

import com.crm.gym.dto.Credentials;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Generated credentials of the new profile and a JWT to use it right away")
public record CredentialsResponse(
        @Schema(example = "John.Smith") String username,
        @Schema(example = "aB3dE5fG7h") String password,
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String token) {

    public static CredentialsResponse of(Credentials credentials, String token) {
        return new CredentialsResponse(credentials.username(), credentials.password(), token);
    }

    @Override
    public String toString() {
        return "CredentialsResponse{username='" + username + "'}";
    }
}
