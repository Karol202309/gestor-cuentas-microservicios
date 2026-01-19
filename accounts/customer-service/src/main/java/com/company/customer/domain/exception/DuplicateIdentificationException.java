package com.company.customer.domain.exception;

public class DuplicateIdentificationException extends RuntimeException {
    public DuplicateIdentificationException(String message) {
        super(message);
    }

    public DuplicateIdentificationException(String message, Throwable cause) {
        super(message, cause);
    }
}

