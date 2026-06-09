package com.shoppingcart.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception thrown when a user input or request parameters fail logic rules.
 * Annotating with @ResponseStatus(HttpStatus.BAD_REQUEST) automatically returns a 400 status.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
