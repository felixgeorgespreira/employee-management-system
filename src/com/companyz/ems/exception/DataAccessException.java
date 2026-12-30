package com.companyz.ems.exception;

/** Wraps a SQLException so the UI never has to deal with JDBC types. */
public class DataAccessException extends EmsException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
