package com.companyz.ems.model;

/** The four ways an employee can be searched for. */
public enum SearchType {
    NAME("Name"),
    DOB("Date of birth (YYYY-MM-DD)"),
    SSN("SSN (###-##-####)"),
    EMP_ID("Employee ID");

    private final String label;

    SearchType(String label) {
        this.label = label;
    }

    @Override
    public String toString() { return label; }
}
