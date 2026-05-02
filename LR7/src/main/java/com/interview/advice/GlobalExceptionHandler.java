package com.interview.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.interview.exception.UserException;
import com.interview.exception.AccessDeniedException;
import com.interview.exception.EntityNotFoundException;
import com.interview.model.ApiStatusResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserException.class)
    public ResponseEntity<ApiStatusResponse> handleBadRequest(Exception exception) {
        var status = HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(ApiStatusResponse.builder().code(status.value())
                .status(status.name()).message(exception.getMessage()).build(), status);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiStatusResponse> handleNotFound(Exception exception) {
        var status = HttpStatus.NOT_FOUND;
        return new ResponseEntity<>(ApiStatusResponse.builder().code(status.value())
                .status(status.name()).message(exception.getMessage()).build(), status);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiStatusResponse> handleAccess(Exception exception) {
        var status = HttpStatus.FORBIDDEN;
        return new ResponseEntity<>(ApiStatusResponse.builder().code(status.value())
                .status(status.name()).message(exception.getMessage()).build(), status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiStatusResponse> handleException(Exception exception) {
        var status = HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(ApiStatusResponse.builder().code(status.value())
                .status(status.name()).message(exception.getMessage()).build(), status);
    }
}
