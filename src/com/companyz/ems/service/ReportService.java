package com.companyz.ems.service;

import com.companyz.ems.dao.EmployeeDAO;
import com.companyz.ems.dao.PayrollDAO;
import com.companyz.ems.exception.InvalidInputException;
import com.companyz.ems.model.Employee;
import com.companyz.ems.model.PayStatement;
import com.companyz.ems.model.PayTotal;
import com.companyz.ems.model.Role;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The payroll and employee reports from the user story. */
public class ReportService {
    private final PayrollDAO payroll;
    private final EmployeeDAO employees;
    private final AuthService auth;

    public ReportService(PayrollDAO payroll, EmployeeDAO employees, AuthService auth) {
        this.payroll = payroll;
        this.employees = employees;
        this.auth = auth;
    }

    /** Pay statement history, most recent pay date first (an employee may only see their own). */
    public List<PayStatement> payHistory(int empId) {
        auth.requireSelfOrAdmin(empId);
        return payroll.findByEmpId(empId);
    }

    public List<PayTotal> totalPayByJobTitle(YearMonth month) {
        auth.requireRole(Role.HR_ADMIN);
        return payroll.totalPayByJobTitle(month);
    }

    public List<PayTotal> totalPayByDivision(YearMonth month) {
        auth.requireRole(Role.HR_ADMIN);
        return payroll.totalPayByDivision(month);
    }

    /** New hires in a date range (available to all logged-in users). */
    public List<Employee> newHires(LocalDate from, LocalDate to) {
        auth.currentUser();
        if (from == null || to == null) {
            throw new InvalidInputException("Enter both a start and an end date (YYYY-MM-DD)");
        }
        if (to.isBefore(from)) {
            throw new InvalidInputException("End date must be on or after the start date");
        }
        return employees.findHiredBetween(from, to);
    }

    /** Every employee grouped by job title (keys in job title order). */
    public Map<String, List<Employee>> employeesByJobTitle() {
        auth.requireRole(Role.HR_ADMIN);
        Map<String, List<Employee>> groups = new LinkedHashMap<>();
        for (Employee e : employees.findAllOrderByJobTitle()) {
            String title = e.getJobTitle() == null ? "(No job title)" : e.getJobTitle().getTitle();
            groups.computeIfAbsent(title, k -> new ArrayList<>()).add(e);
        }
        return groups;
    }
}
