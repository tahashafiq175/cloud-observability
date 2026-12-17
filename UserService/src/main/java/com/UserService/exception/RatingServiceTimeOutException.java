package com.UserService.exception;

public class RatingServiceTimeOutException extends RuntimeException {
    public RatingServiceTimeOutException(String message) {
        super(message);
    }
}
