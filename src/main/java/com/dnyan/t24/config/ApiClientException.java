package com.dnyan.t24.config;


/**
 * Custom runtime exception for API client errors.
 */
public class ApiClientException extends RuntimeException {
    public ApiClientException(String message) {
        super(message);
    }

    public ApiClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
