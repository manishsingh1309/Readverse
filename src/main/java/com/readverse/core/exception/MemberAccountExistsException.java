package com.readverse.core.exception;

/**
 * Exception thrown when a member account already exists with given credentials
 */
public class MemberAccountExistsException extends RuntimeException {
    public MemberAccountExistsException(String message) {
        super(message);
    }
    
    public MemberAccountExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
