package com.companyz.ems.model;

import java.math.BigDecimal;

/** One employee's salary before and after a percentage increase. */
public class SalaryChange {
    private final int empId;
    private final String name;
    private final BigDecimal oldSalary;
    private final BigDecimal newSalary;

    public SalaryChange(int empId, String name, BigDecimal oldSalary, BigDecimal newSalary) {
        this.empId = empId;
        this.name = name;
        this.oldSalary = oldSalary;
        this.newSalary = newSalary;
    }

    public int getEmpId() { return empId; }
    public String getName() { return name; }
    public BigDecimal getOldSalary() { return oldSalary; }
    public BigDecimal getNewSalary() { return newSalary; }
}
