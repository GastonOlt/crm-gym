package com.crm.gym.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT to send as 'Authorization: Bearer <token>'")
public record TokenResponse(@Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String token) {

    @Override
    public String toString() {
        return "TokenResponse{token='***'}";
    }
}
