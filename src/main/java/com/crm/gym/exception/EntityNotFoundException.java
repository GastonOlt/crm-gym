package com.crm.gym.exception;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(Class<?> entityType, Object identifier) {
        super(entityType.getSimpleName() + " '" + identifier + "' not found");
    }
}
