package com.crm.gym.exception;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(Class<?> entityType, Long id) {
        super(entityType.getSimpleName() + " with id " + id + " not found");
    }
}
