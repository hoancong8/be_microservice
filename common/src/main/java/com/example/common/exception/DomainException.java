package com.example.common.exception;

import lombok.Getter;

@Getter
public class DomainException extends RuntimeException {

    private final DomainErrorType errorType;

    public DomainException(DomainErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }
}
