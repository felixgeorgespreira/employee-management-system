package com.companyz.ems.exception;

import java.util.Collections;
import java.util.List;

/** Thrown when one or more form fields are invalid. Holds every error so they can be shown together. */
public class ValidationException extends EmsException {
    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = Collections.unmodifiableList(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
