package com.companyz.ems.exception;

/** Thrown when a single input (e.g. salary range or percentage) is not valid. */
public class InvalidInputException extends EmsException {
    public InvalidInputException(String message) {
        super(message);
    }
}
