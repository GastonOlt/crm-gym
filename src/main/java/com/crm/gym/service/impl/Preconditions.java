package com.crm.gym.service.impl;

import com.crm.gym.model.User;

final class Preconditions {

    private Preconditions() {
    }

    static void requirePresent(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }

    static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    static void requirePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a positive number");
        }
    }

    static void requireNames(User user) {
        requirePresent(user, "user");
        requireText(user.getFirstName(), "firstName");
        requireText(user.getLastName(), "lastName");
    }
}
