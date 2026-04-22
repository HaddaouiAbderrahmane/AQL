package com.tp.integration;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
