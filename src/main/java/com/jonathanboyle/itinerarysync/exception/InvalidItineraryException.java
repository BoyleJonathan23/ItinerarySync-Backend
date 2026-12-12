package com.jonathanboyle.itinerarysync.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidItineraryException extends RuntimeException {
    public InvalidItineraryException(String message) {
        super(message);
    }
}
