package com.companyz.ems.dao;

import com.companyz.ems.model.PayStatement;
import com.companyz.ems.model.PayTotal;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of {@link PayrollDAO} for MySQL. */
public class MySQLPayrollDAO extends BaseDAO implements PayrollDAO {

    public MySQLPayrollDAO(ConnectionProvider connections) {
        super(connections);
    }

    @Override
    public List<PayStatement> findByEmpId(int empId) {
        String sql = "SELECT payID, empid, pay_date, earnings, fed_tax, fed_med, fed_SS, "
                   + "state_tax, retire_401k, health_care "
                   + "FROM payroll WHERE empid = ? ORDER BY pay_date DESC, payID DESC";
        List<PayStatement> result = new ArrayList<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PayStatement p = new PayStatement();
                    p.setPayId(rs.getInt("payID"));
                    p.setEmpId(rs.getInt("empid"));
                    p.setPayDate(getDate(rs, "pay_date"));
                    p.setEarnings(getMoney(rs, "earnings"));
                    p.setFedTax(getMoney(rs, "fed_tax"));
                    p.setFedMed(getMoney(rs, "fed_med"));
                    p.setFedSS(getMoney(rs, "fed_SS"));
                    p.setStateTax(getMoney(rs, "state_tax"));
                    p.setRetire401k(getMoney(rs, "retire_401k"));
                    p.setHealthCare(getMoney(rs, "health_care"));
                    result.add(p);
                }
            }
        } catch (SQLException e) {
            throw failure("Reading pay statements", e);
        }
        return result;
    }

    @Override
    public List<PayTotal> totalPayByJobTitle(YearMonth month) {
        String sql = "SELECT jt.job_title AS group_name, COUNT(DISTINCT p.empid) AS employees, "
                   + "       SUM(p.earnings) AS total "
                   + "FROM payroll p "
                   + "JOIN employee_job_titles ejt ON ejt.empid = p.empid "
                   + "JOIN job_titles jt ON jt.job_title_id = ejt.job_title_id "
                   + "WHERE p.pay_date >= ? AND p.pay_date < ? "
                   + "GROUP BY jt.job_title_id, jt.job_title ORDER BY jt.job_title";
        return totals(sql, month);
    }

    @Override
    public List<PayTotal> totalPayByDivision(YearMonth month) {
        String sql = "SELECT dv.Name AS group_name, COUNT(DISTINCT p.empid) AS employees, "
                   + "       SUM(p.earnings) AS total "
                   + "FROM payroll p "
                   + "JOIN employee_division ed ON ed.empid = p.empid "
                   + "JOIN division dv ON dv.ID = ed.div_ID "
                   + "WHERE p.pay_date >= ? AND p.pay_date < ? "
                   + "GROUP BY dv.ID, dv.Name ORDER BY dv.Name";
        return totals(sql, month);
    }

    /** Runs a grouped total query for every pay date inside the given month. */
    private List<PayTotal> totals(String sql, YearMonth month) {
        List<PayTotal> result = new ArrayList<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new PayTotal(rs.getString("group_name"),
                            rs.getInt("employees"), getMoney(rs, "total")));
                }
            }
        } catch (SQLException e) {
            throw failure("Payroll report", e);
        }
        return result;
    }
}
