package com.interview.exception;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String name, Long id) {
        super(String.format("%s not found with id: %d", name, id));
    }
}
