package com.companyz.ems.dao;

import com.companyz.ems.model.PayStatement;
import com.companyz.ems.model.PayTotal;

import java.time.YearMonth;
import java.util.List;

/** Data access for the payroll table and the payroll reports. */
public interface PayrollDAO {
    /** Pay statements for one employee, most recent pay date first. */
    List<PayStatement> findByEmpId(int empId);

    List<PayTotal> totalPayByJobTitle(YearMonth month);

    List<PayTotal> totalPayByDivision(YearMonth month);
}
