package com.companyz.ems.service;

import com.companyz.ems.model.Address;
import com.companyz.ems.model.Demographics;
import com.companyz.ems.model.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Checks every employee field before it is saved and collects all errors at once. */
public class EmployeeValidator {
    private static final int MAX_NAME = 65;
    private static final String EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";
    private static final String SSN = "\\d{3}-\\d{2}-\\d{4}";
    private static final String ZIP = "\\d{5}(-\\d{4})?";
    private static final String PHONE = "\\d{3}-\\d{3}-\\d{4}";

    public List<String> validate(Employee e) {
        List<String> errors = new ArrayList<>();
        LocalDate today = LocalDate.now();

        checkName(e.getFirstName(), "First name", errors);
        checkName(e.getLastName(), "Last name", errors);
        if (isBlank(e.getEmail()) || !e.getEmail().trim().matches(EMAIL) || e.getEmail().trim().length() > 65) {
            errors.add("Email must look like name@domain.com");
        }
        if (isBlank(e.getSsn()) || !e.getSsn().trim().matches(SSN)) {
            errors.add("SSN must be in the form ###-##-####");
        }
        BigDecimal salary = e.getSalary();
        if (salary == null || salary.signum() <= 0) {
            errors.add("Salary must be greater than 0");
        } else if (salary.stripTrailingZeros().scale() > 2) {
            errors.add("Salary can have at most 2 decimal places");
        } else if (salary.compareTo(new BigDecimal("99999999.99")) > 0) {
            errors.add("Salary is too large");
        }
        if (e.getHireDate() == null) {
            errors.add("Hire date is required (YYYY-MM-DD)");
        } else if (e.getHireDate().isAfter(today)) {
            errors.add("Hire date cannot be in the future");
        }

        Address a = e.getAddress();
        if (a == null) {
            errors.add("Address is required");
        } else {
            if (isBlank(a.getStreet()) || a.getStreet().trim().length() > 100) {
                errors.add("Street is required (max 100 characters)");
            }
            if (a.getCity() == null || isBlank(a.getCity().getName()) || a.getCity().getName().trim().length() > 100) {
                errors.add("City is required (max 100 characters)");
            }
            if (a.getState() == null || (a.getState().getStateId() == null && isBlank(a.getState().getAbbreviation()))) {
                errors.add("State is required");
            }
            if (isBlank(a.getZip()) || !a.getZip().trim().matches(ZIP)) {
                errors.add("Zip must be 5 digits (or ZIP+4, e.g. 30303-1234)");
            }
        }

        Demographics d = e.getDemographics();
        if (d == null || d.getDob() == null) {
            errors.add("Date of birth is required (YYYY-MM-DD)");
        } else {
            if (d.getDob().isAfter(today)) {
                errors.add("Date of birth cannot be in the future");
            }
            checkPhone(d.getMobilePhone(), "Mobile phone", errors);
            checkPhone(d.getEmergencyContactMobile(), "Emergency contact mobile", errors);
            if (!isBlank(d.getEmergencyContactName()) && d.getEmergencyContactName().trim().length() > 100) {
                errors.add("Emergency contact name is too long (max 100 characters)");
            }
        }

        if (e.getJobTitle() == null) {
            errors.add("Job title is required");
        }
        if (e.getDivision() == null) {
            errors.add("Division is required");
        }
        return errors;
    }

    private static void checkName(String name, String field, List<String> errors) {
        if (isBlank(name)) {
            errors.add(field + " is required");
        } else if (name.trim().length() > MAX_NAME) {
            errors.add(field + " must be " + MAX_NAME + " characters or fewer");
        }
    }

    /** Phone numbers are optional, but if given they must be ###-###-####. */
    private static void checkPhone(String phone, String field, List<String> errors) {
        if (!isBlank(phone) && !phone.trim().matches(PHONE)) {
            errors.add(field + " must be in the form ###-###-####");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
