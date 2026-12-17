package com.UserService.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ResourceNotFoundException extends RuntimeException{
    public ResourceNotFoundException(String message) {
        super(message);
        log.error("ResourceNotFoundException: is occured " );
    }
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
