package com.companyz.ems.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One pay statement (one row of the payroll table). */
public class PayStatement {
    private int payId;
    private int empId;
    private LocalDate payDate;
    private BigDecimal earnings;
    private BigDecimal fedTax;
    private BigDecimal fedMed;
    private BigDecimal fedSS;
    private BigDecimal stateTax;
    private BigDecimal retire401k;
    private BigDecimal healthCare;

    public int getPayId() { return payId; }
    public void setPayId(int payId) { this.payId = payId; }
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public LocalDate getPayDate() { return payDate; }
    public void setPayDate(LocalDate payDate) { this.payDate = payDate; }
    public BigDecimal getEarnings() { return earnings; }
    public void setEarnings(BigDecimal earnings) { this.earnings = earnings; }
    public BigDecimal getFedTax() { return fedTax; }
    public void setFedTax(BigDecimal fedTax) { this.fedTax = fedTax; }
    public BigDecimal getFedMed() { return fedMed; }
    public void setFedMed(BigDecimal fedMed) { this.fedMed = fedMed; }
    public BigDecimal getFedSS() { return fedSS; }
    public void setFedSS(BigDecimal fedSS) { this.fedSS = fedSS; }
    public BigDecimal getStateTax() { return stateTax; }
    public void setStateTax(BigDecimal stateTax) { this.stateTax = stateTax; }
    public BigDecimal getRetire401k() { return retire401k; }
    public void setRetire401k(BigDecimal retire401k) { this.retire401k = retire401k; }
    public BigDecimal getHealthCare() { return healthCare; }
    public void setHealthCare(BigDecimal healthCare) { this.healthCare = healthCare; }

    /** Sum of all deductions on this statement. */
    public BigDecimal getTotalDeductions() {
        return zero(fedTax).add(zero(fedMed)).add(zero(fedSS)).add(zero(stateTax))
                .add(zero(retire401k)).add(zero(healthCare));
    }

    /** Earnings minus all deductions. */
    public BigDecimal getNetPay() {
        return zero(earnings).subtract(getTotalDeductions());
    }

    private static BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
