package com.companyz.ems.service;

import com.companyz.ems.dao.EmployeeDAO;
import com.companyz.ems.exception.InvalidInputException;
import com.companyz.ems.model.Employee;
import com.companyz.ems.model.Role;
import com.companyz.ems.model.SalaryChange;

import java.math.BigDecimal;
import java.util.List;

/** Percentage salary increases for every employee whose salary is in a range. */
public class SalaryService {
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final BigDecimal ONE_CENT = new BigDecimal("0.01");

    private final EmployeeDAO employees;
    private final AuthService auth;

    public SalaryService(EmployeeDAO employees, AuthService auth) {
        this.employees = employees;
        this.auth = auth;
    }

    /** Rule: 0 <= min <= max and 0 < pct <= 100. */
    public void validate(BigDecimal minSalary, BigDecimal maxSalary, BigDecimal pct) {
        if (minSalary == null || maxSalary == null || pct == null) {
            throw new InvalidInputException("Enter the salary range and a percentage");
        }
        if (minSalary.signum() < 0) {
            throw new InvalidInputException("Minimum salary cannot be negative");
        }
        if (maxSalary.compareTo(minSalary) < 0) {
            throw new InvalidInputException("Maximum salary must be greater than or equal to the minimum");
        }
        if (pct.signum() <= 0 || pct.compareTo(ONE_HUNDRED) > 0) {
            throw new InvalidInputException("Percentage must be greater than 0 and at most 100");
        }
    }

    /** Converts "salary less than T" into the inclusive range [0, T - 0.01] (salaries have 2 decimals). */
    public BigDecimal[] rangeBelow(BigDecimal threshold) {
        if (threshold == null || threshold.signum() <= 0) {
            throw new InvalidInputException("Salary amount must be greater than 0");
        }
        return new BigDecimal[] {BigDecimal.ZERO, threshold.subtract(ONE_CENT)};
    }

    /** Employees who would get the raise (used for the confirmation message). */
    public List<Employee> preview(BigDecimal minSalary, BigDecimal maxSalary, BigDecimal pct) {
        auth.requireRole(Role.HR_ADMIN);
        validate(minSalary, maxSalary, pct);
        return employees.findBySalaryRange(minSalary, maxSalary);
    }

    /** Applies the raise and returns each employee's old and new salary. */
    public List<SalaryChange> applyRaise(BigDecimal minSalary, BigDecimal maxSalary, BigDecimal pct) {
        auth.requireRole(Role.HR_ADMIN);
        validate(minSalary, maxSalary, pct);
        return employees.updateSalaryInRange(minSalary, maxSalary, pct);
    }
}
