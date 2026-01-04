package com.readverse.core.exception;

/**
 * Exception thrown when authentication credentials are invalid
 */
public class AuthenticationFailureException extends RuntimeException {
    public AuthenticationFailureException(String message) {
        super(message);
    }
    
    public AuthenticationFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
