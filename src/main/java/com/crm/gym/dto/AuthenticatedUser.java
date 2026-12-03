package com.crm.gym.dto;

import com.crm.gym.model.UserRole;

public record AuthenticatedUser(String username, UserRole role) {
}
