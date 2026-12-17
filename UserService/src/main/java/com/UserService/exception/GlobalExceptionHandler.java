package com.UserService.exception;

import com.UserService.payload.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handlerResourceNotFoundException(ResourceNotFoundException exception) {
        String message = exception.getMessage();
        ApiResponse build = ApiResponse.builder().
                message(message).
                success(true).
                httpStatus(HttpStatus.NOT_FOUND).build();
        return  new ResponseEntity<>(build, HttpStatus.NOT_FOUND);
    };

    @ExceptionHandler(RatingServiceTimeOutException.class)
    public ResponseEntity<ApiResponse> handlerRatingServiceTimeOutException(RatingServiceTimeOutException exception) {
        String message = exception.getMessage();
        ApiResponse build=ApiResponse.builder()
                .message(exception.getMessage())
                .success(false)
                .httpStatus(HttpStatus.SERVICE_UNAVAILABLE)
                .build();
        return new ResponseEntity<>(build, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
