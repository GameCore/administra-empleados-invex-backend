package com.invex.employer.domain.exception;

public class EmployerException extends RuntimeException {

    public enum Type {
        NOT_FOUND,
        BUSINESS_RULE
    }

    private final Type type;

    public EmployerException(String message) {
        super(message);
        this.type = Type.BUSINESS_RULE;
    }

    public EmployerException(String message, Type type) {
        super(message);
        this.type = type;
    }

    public EmployerException(Long id) {
        super("Employer not found with id: " + id);
        this.type = Type.NOT_FOUND;
    }

    public Type getType() {
        return type;
    }
}