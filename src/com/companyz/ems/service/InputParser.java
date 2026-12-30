package com.companyz.ems.service;

import com.companyz.ems.exception.InvalidInputException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Turns text typed into the screens into typed values, with clear error messages. */
public final class InputParser {
    private InputParser() { }

    public static int parseEmpId(String text) {
        String value = text == null ? "" : text.trim();
        if (!value.matches("\\d{1,9}") || Integer.parseInt(value) <= 0) {
            throw new InvalidInputException("Employee ID must be a positive whole number");
        }
        return Integer.parseInt(value);
    }

    public static BigDecimal parseMoney(String text, String fieldName) {
        String value = text == null ? "" : text.trim().replace(",", "").replace("$", "");
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a number");
        }
    }

    /** Blank text gives null so optional dates can be left empty. */
    public static LocalDate parseDate(String text, String fieldName) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(fieldName + " must be a date in the form YYYY-MM-DD");
        }
    }

    public static YearMonth parseMonth(String text) {
        try {
            return YearMonth.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Month must be in the form YYYY-MM (e.g. 2026-11)");
        }
    }
}
