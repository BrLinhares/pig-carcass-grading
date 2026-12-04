package com.brlinhares.carcassgrading.exception;

/**
 * A business rule was violated (HTTP 422). {@code rule} is the SRS rule id, e.g. "RN02", and the
 * message is shown to the user, so it is written in Portuguese.
 */
public class BusinessRuleException extends RuntimeException {

    private final String rule;

    public BusinessRuleException(String rule, String message) {
        super(message);
        this.rule = rule;
    }

    public String getRule() {
        return rule;
    }
}
