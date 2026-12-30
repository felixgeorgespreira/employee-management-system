package com.companyz.ems.ui;

import com.companyz.ems.service.AuthService;
import com.companyz.ems.service.EmployeeService;
import com.companyz.ems.service.ReportService;
import com.companyz.ems.service.SalaryService;

/** The services the screens use. Screens never talk to DAOs or SQL directly. */
public class AppContext {
    private final AuthService auth;
    private final EmployeeService employees;
    private final SalaryService salaries;
    private final ReportService reports;

    public AppContext(AuthService auth, EmployeeService employees, SalaryService salaries, ReportService reports) {
        this.auth = auth;
        this.employees = employees;
        this.salaries = salaries;
        this.reports = reports;
    }

    public AuthService auth() { return auth; }
    public EmployeeService employees() { return employees; }
    public SalaryService salaries() { return salaries; }
    public ReportService reports() { return reports; }
}
