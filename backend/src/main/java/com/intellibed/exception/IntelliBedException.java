package com.intellibed.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class IntelliBedException extends RuntimeException {
    private final HttpStatus status;

    public IntelliBedException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
