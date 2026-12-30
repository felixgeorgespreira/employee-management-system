package com.companyz.ems.exception;

/** Thrown when the logged-in user's role does not allow an operation. */
public class AccessDeniedException extends EmsException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
