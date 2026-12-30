package com.companyz.ems.exception;

/** Thrown when a login fails (bad credentials or locked account). */
public class AuthenticationException extends EmsException {
    public AuthenticationException(String message) {
        super(message);
    }
}
