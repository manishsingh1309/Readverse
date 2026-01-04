package com.readverse.core.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralized exception handling for the Literature Analytics Platform
 * Provides consistent error responses across all endpoints
 */
@RestControllerAdvice
public class PlatformExceptionHandler {
    
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(EntityNotFoundException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.NOT_FOUND.value())
            .errorCategory("RESOURCE_NOT_LOCATED")
            .errorMessage(ex.getMessage())
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(PublicationDuplicateException.class)
    public ResponseEntity<ErrorResponse> handlePublicationDuplicate(PublicationDuplicateException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.CONFLICT.value())
            .errorCategory("DUPLICATE_PUBLICATION")
            .errorMessage(ex.getMessage())
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(MemberAccountExistsException.class)
    public ResponseEntity<ErrorResponse> handleMemberExists(MemberAccountExistsException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.CONFLICT.value())
            .errorCategory("MEMBER_ALREADY_REGISTERED")
            .errorMessage(ex.getMessage())
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(AuthenticationFailureException.class)
    public ResponseEntity<ErrorResponse> handleAuthFailure(AuthenticationFailureException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.UNAUTHORIZED.value())
            .errorCategory("AUTHENTICATION_FAILED")
            .errorMessage(ex.getMessage())
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.FORBIDDEN.value())
            .errorCategory("ACCESS_RESTRICTED")
            .errorMessage("You do not have permission to access this resource")
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(validationErrors, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .errorCategory("INVALID_INPUT")
            .errorMessage(ex.getMessage())
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .errorCategory("INTERNAL_SYSTEM_ERROR")
            .errorMessage("An unexpected error occurred. Please contact support.")
            .requestPath(request.getDescription(false))
            .build();
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
