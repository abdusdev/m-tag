package com.aio.plate.controller;

import com.aio.plate.service.ApiException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns every failure into the same JSON shape: {"message": "..."}. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Error> business(ApiException exception) {
        return respond(exception.getStatus(), exception.getMessage());
    }

    /** A status change that the current status does not allow. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Error> wrongState(IllegalStateException exception) {
        return respond(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Error> invalid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return respond(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Error> unreadable() {
        return respond(HttpStatus.BAD_REQUEST, "Invalid request body");
    }

    @ExceptionHandler({
        DataIntegrityViolationException.class,
        OptimisticLockingFailureException.class
    })
    public ResponseEntity<Error> clash() {
        return respond(HttpStatus.CONFLICT, "The data changed or already exists. Please retry");
    }

    private ResponseEntity<Error> respond(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new Error(message));
    }

    public record Error(String message) {}
}
