package com.companyz.ems.exception;

/** Thrown when no employee exists for the given empid. */
public class EmployeeNotFoundException extends EmsException {
    public EmployeeNotFoundException(int empId) {
        super("No match for employee ID " + empId);
    }
}
