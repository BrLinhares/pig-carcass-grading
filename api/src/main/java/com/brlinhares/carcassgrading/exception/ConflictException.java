package com.brlinhares.carcassgrading.exception;

/** Invalid state for the operation, e.g. changing a validated batch (HTTP 409, RN08). */
public class ConflictException extends BusinessRuleException {

    public ConflictException(String rule, String message) {
        super(rule, message);
    }
}
