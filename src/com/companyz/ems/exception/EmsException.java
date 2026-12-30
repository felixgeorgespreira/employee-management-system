package com.companyz.ems.exception;

/** Base class for every error the application reports to the user. */
public abstract class EmsException extends RuntimeException {
    protected EmsException(String message) {
        super(message);
    }

    protected EmsException(String message, Throwable cause) {
        super(message, cause);
    }
}
