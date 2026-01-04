package com.readverse.core.exception;

/**
 * Exception thrown when attempting to create a publication that already exists
 */
public class PublicationDuplicateException extends RuntimeException {
    public PublicationDuplicateException(String message) {
        super(message);
    }
    
    public PublicationDuplicateException(String message, Throwable cause) {
        super(message, cause);
    }
}
