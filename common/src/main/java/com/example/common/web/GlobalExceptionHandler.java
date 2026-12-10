package com.example.common.web;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<DomainErrorType, HttpStatus> STATUS_MAP = Map.of(
            DomainErrorType.NOT_FOUND, HttpStatus.NOT_FOUND,
            DomainErrorType.CONFLICT, HttpStatus.CONFLICT,
            DomainErrorType.FORBIDDEN, HttpStatus.FORBIDDEN,
            DomainErrorType.UNAUTHORIZED, HttpStatus.UNAUTHORIZED,
            DomainErrorType.BAD_REQUEST, HttpStatus.BAD_REQUEST,
            DomainErrorType.SERVICE_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE
    );

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException ex) {
        HttpStatus status = STATUS_MAP.getOrDefault(ex.getErrorType(), HttpStatus.BAD_REQUEST);
        return ProblemDetail.forStatusAndDetail(status, ex.getMessage());
    }
}
