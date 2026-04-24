package com.protfolio.api.demo.common;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleReponseStatus(
            ResponseStatusException ex, 
            HttpServletRequest request
    ) {
        log.warn("Not found: method={} path={} message={}", 
                request.getMethod(),
                request.getRequestURI(),
                ex.getStatusCode().value(),
                ex.getMessage()
        );

        String requestId = MDC.get("requestId");

        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(), 
                requestId,
                ex.getStatusCode().value(), 
                "TASK_NOT_FOUND",
                HttpStatus.NOT_FOUND.getReasonPhrase(), 
                ex.getReason(), 
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, 
            HttpServletRequest request
    ) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                            .findFirst()
                            .map(error -> error.getDefaultMessage())
                            .orElse("validation error");

        log.warn("Validation error: method={} path={} message={}", 
                request.getMethod(),
                request.getRequestURI(),
                message
        );

        String requestId = MDC.get("requestId");

        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(), 
                requestId,
                HttpStatus.BAD_REQUEST.value(), 
                "VALIDATAION_ERROR",
                HttpStatus.BAD_REQUEST.getReasonPhrase(), 
                message, 
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex, 
            HttpServletRequest request
    ) {

        log.error("Unexpected error: method={} path={} message={}", 
                request.getMethod(),
                request.getRequestURI(),
                ex
        );

        String requestId = MDC.get("requestId");
        
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(), 
                requestId,
                HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), 
                "Unexpected error occurred", 
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
