package com.companyz.ems.model;

import java.math.BigDecimal;

/** One line of a "total pay for month" report (by job title or by division). */
public class PayTotal {
    private final String groupName;
    private final int employeeCount;
    private final BigDecimal totalPay;

    public PayTotal(String groupName, int employeeCount, BigDecimal totalPay) {
        this.groupName = groupName;
        this.employeeCount = employeeCount;
        this.totalPay = totalPay;
    }

    public String getGroupName() { return groupName; }
    public int getEmployeeCount() { return employeeCount; }
    public BigDecimal getTotalPay() { return totalPay; }
}
