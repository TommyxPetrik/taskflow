package com.taskflow.backend.exception;

public class InvalidTaskStatusException
        extends RuntimeException {

    public InvalidTaskStatusException(String message) {
        super(message);
    }
}