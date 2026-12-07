package com.resolveai.incident.exception;

public class InvalidTokenException
        extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}