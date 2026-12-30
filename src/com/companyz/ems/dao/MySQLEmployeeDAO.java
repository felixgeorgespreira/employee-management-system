package com.companyz.ems.dao;

import com.companyz.ems.exception.DataAccessException;
import com.companyz.ems.model.Address;
import com.companyz.ems.model.City;
import com.companyz.ems.model.Demographics;
import com.companyz.ems.model.Division;
import com.companyz.ems.model.Employee;
import com.companyz.ems.model.JobTitle;
import com.companyz.ems.model.SalaryChange;
import com.companyz.ems.model.SearchCriteria;
import com.companyz.ems.model.State;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of {@link EmployeeDAO} for MySQL. Every statement uses
 * PreparedStatement parameters, and every multi-table change runs in one transaction.
 */
public class MySQLEmployeeDAO extends BaseDAO implements EmployeeDAO {

    private static final String SELECT_EMPLOYEE =
            "SELECT e.empid, e.Fname, e.Lname, e.email, e.HireDate, e.Salary, e.SSN, "
          + "       a.street, a.zip, c.cityID, c.city_name, s.stateID, s.state_abbr, "
          + "       d.DOB, d.mobile_phone, d.emergency_contact_name, d.emergency_contact_mobile, "
          + "       jt.job_title_id, jt.job_title, dv.ID AS div_id, dv.Name AS div_name "
          + "FROM employees e "
          + "LEFT JOIN addresses a ON a.empid = e.empid "
          + "LEFT JOIN cities c ON c.cityID = a.cityID "
          + "LEFT JOIN states s ON s.stateID = a.stateID "
          + "LEFT JOIN demographics d ON d.empid = e.empid "
          + "LEFT JOIN employee_job_titles ejt ON ejt.empid = e.empid "
          + "LEFT JOIN job_titles jt ON jt.job_title_id = ejt.job_title_id "
          + "LEFT JOIN employee_division ed ON ed.empid = e.empid "
          + "LEFT JOIN division dv ON dv.ID = ed.div_ID ";

    /** Child tables removed before the employees row when an employee is deleted. */
    private static final String[] DEPENDENT_TABLES = {
        "payroll", "employee_job_titles", "employee_division",
        "addresses", "demographics", "user_accounts"
    };

    public MySQLEmployeeDAO(ConnectionProvider connections) {
        super(connections);
    }

    // ------------------------------------------------------------------ reads

    @Override
    public Optional<Employee> findById(int empId) {
        List<Employee> found = query(SELECT_EMPLOYEE + "WHERE e.empid = ?", empId);
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    @Override
    public List<Employee> search(SearchCriteria criteria, Integer onlyEmpId) {
        StringBuilder sql = new StringBuilder(SELECT_EMPLOYEE).append("WHERE ");
        List<Object> params = new ArrayList<>();
        String value = criteria.getValue();
        switch (criteria.getType()) {
            case NAME:
                String like = "%" + value + "%";
                sql.append("(e.Fname LIKE ? OR e.Lname LIKE ? OR CONCAT(e.Fname, ' ', e.Lname) LIKE ?) ");
                params.add(like);
                params.add(like);
                params.add(like);
                break;
            case DOB:
                sql.append("d.DOB = ? ");
                params.add(java.sql.Date.valueOf(LocalDate.parse(value)));
                break;
            case SSN:
                sql.append("e.SSN = ? ");
                params.add(value);
                break;
            case EMP_ID:
                sql.append("e.empid = ? ");
                params.add(Integer.parseInt(value));
                break;
            default:
                throw new IllegalArgumentException("Unknown search type " + criteria.getType());
        }
        if (onlyEmpId != null) {
            sql.append("AND e.empid = ? ");
            params.add(onlyEmpId);
        }
        sql.append("ORDER BY e.Lname, e.Fname, e.empid");
        return query(sql.toString(), params.toArray());
    }

    @Override
    public boolean ssnExists(String ssn, Integer excludeEmpId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE SSN = ? AND empid <> ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ssn);
            ps.setInt(2, excludeEmpId == null ? -1 : excludeEmpId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw failure("SSN check", e);
        }
    }

    @Override
    public List<Employee> findBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        return query(SELECT_EMPLOYEE + "WHERE e.Salary BETWEEN ? AND ? ORDER BY e.Salary, e.empid",
                minSalary, maxSalary);
    }

    @Override
    public List<Employee> findHiredBetween(LocalDate from, LocalDate to) {
        return query(SELECT_EMPLOYEE + "WHERE e.HireDate BETWEEN ? AND ? ORDER BY e.HireDate, e.Lname",
                java.sql.Date.valueOf(from), java.sql.Date.valueOf(to));
    }

    @Override
    public List<Employee> findAllOrderByJobTitle() {
        return query(SELECT_EMPLOYEE
                + "ORDER BY jt.job_title IS NULL, jt.job_title, e.Lname, e.Fname");
    }

    private List<Employee> query(String sql, Object... params) {
        List<Employee> result = new ArrayList<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read employee data: " + e.getMessage(), e);
        }
        return result;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmpId(rs.getInt("empid"));
        emp.setFirstName(rs.getString("Fname"));
        emp.setLastName(rs.getString("Lname"));
        emp.setEmail(rs.getString("email"));
        emp.setHireDate(getDate(rs, "HireDate"));
        emp.setSalary(rs.getBigDecimal("Salary"));
        emp.setSsn(rs.getString("SSN"));

        if (rs.getString("street") != null) {
            emp.setAddress(new Address(
                    rs.getString("street"),
                    new City(getInteger(rs, "cityID"), rs.getString("city_name")),
                    new State(getInteger(rs, "stateID"), rs.getString("state_abbr")),
                    rs.getString("zip")));
        }
        if (rs.getDate("DOB") != null) {
            emp.setDemographics(new Demographics(
                    getDate(rs, "DOB"),
                    rs.getString("mobile_phone"),
                    rs.getString("emergency_contact_name"),
                    rs.getString("emergency_contact_mobile")));
        }
        Integer jobTitleId = getInteger(rs, "job_title_id");
        if (jobTitleId != null) {
            emp.setJobTitle(new JobTitle(jobTitleId, rs.getString("job_title")));
        }
        Integer divId = getInteger(rs, "div_id");
        if (divId != null) {
            emp.setDivision(new Division(divId, rs.getString("div_name")));
        }
        return emp;
    }

    // ----------------------------------------------------------------- writes

    @Override
    public int insert(Employee emp) {
        String sql = "INSERT INTO employees (Fname, Lname, email, HireDate, Salary, SSN) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = open();
            conn.setAutoCommit(false);
            int empId;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                setEmployeeColumns(ps, emp);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("MySQL did not return a generated empid");
                    }
                    empId = keys.getInt(1);
                }
            }
            saveChildRows(conn, empId, emp);
            conn.commit();
            return empId;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw failure("Add employee", e);
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public boolean update(Employee emp) {
        String sql = "UPDATE employees SET Fname = ?, Lname = ?, email = ?, HireDate = ?, "
                   + "Salary = ?, SSN = ? WHERE empid = ?";
        Connection conn = null;
        try {
            conn = open();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setEmployeeColumns(ps, emp);
                ps.setInt(7, emp.getEmpId());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }
            saveChildRows(conn, emp.getEmpId(), emp);
            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw failure("Update", e);
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public boolean delete(int empId) {
        Connection conn = null;
        try {
            conn = open();
            conn.setAutoCommit(false);
            for (String table : DEPENDENT_TABLES) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM " + table + " WHERE empid = ?")) {
                    ps.setInt(1, empId);
                    ps.executeUpdate();
                }
            }
            int deleted;
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE empid = ?")) {
                ps.setInt(1, empId);
                deleted = ps.executeUpdate();
            }
            if (deleted == 0) {
                conn.rollback();
                return false;
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw failure("Delete", e);
        } finally {
            closeQuietly(conn);
        }
    }

    @Override
    public List<SalaryChange> updateSalaryInRange(BigDecimal minSalary, BigDecimal maxSalary, BigDecimal pct) {
        String lockSql = "SELECT empid, Fname, Lname, Salary FROM employees "
                       + "WHERE Salary BETWEEN ? AND ? ORDER BY empid FOR UPDATE";
        String updateSql = "UPDATE employees SET Salary = ROUND(Salary * (1 + ? / 100), 2) "
                         + "WHERE Salary BETWEEN ? AND ?";
        Connection conn = null;
        try {
            conn = open();
            conn.setAutoCommit(false);

            // 1. lock the rows that will change and remember their old salary
            Map<Integer, SalaryChange> before = new HashMap<>();
            List<Integer> ids = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setBigDecimal(1, minSalary);
                ps.setBigDecimal(2, maxSalary);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("empid");
                        ids.add(id);
                        before.put(id, new SalaryChange(id,
                                rs.getString("Fname") + " " + rs.getString("Lname"),
                                rs.getBigDecimal("Salary"), null));
                    }
                }
            }
            if (ids.isEmpty()) {
                conn.rollback();
                return new ArrayList<>();
            }

            // 2. one UPDATE for every salary in the range
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, pct);
                ps.setBigDecimal(2, minSalary);
                ps.setBigDecimal(3, maxSalary);
                ps.executeUpdate();
            }

            // 3. read back the new salaries of exactly the rows that were locked
            String placeholders = String.join(", ", java.util.Collections.nCopies(ids.size(), "?"));
            List<SalaryChange> changes = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT empid, Salary FROM employees WHERE empid IN (" + placeholders + ") ORDER BY empid")) {
                for (int i = 0; i < ids.size(); i++) {
                    ps.setInt(i + 1, ids.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        SalaryChange old = before.get(rs.getInt("empid"));
                        changes.add(new SalaryChange(old.getEmpId(), old.getName(),
                                old.getOldSalary(), rs.getBigDecimal("Salary")));
                    }
                }
            }
            conn.commit();
            return changes;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw failure("Salary update", e);
        } finally {
            closeQuietly(conn);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static void setEmployeeColumns(PreparedStatement ps, Employee emp) throws SQLException {
        ps.setString(1, emp.getFirstName().trim());
        ps.setString(2, emp.getLastName().trim());
        setString(ps, 3, emp.getEmail());
        setDate(ps, 4, emp.getHireDate());
        ps.setBigDecimal(5, emp.getSalary());
        ps.setString(6, emp.getSsn().trim());
    }

    /** Inserts or updates the addresses, demographics, job title and division rows for one employee. */
    private void saveChildRows(Connection conn, int empId, Employee emp) throws SQLException {
        Address addr = emp.getAddress();
        if (addr != null) {
            int cityId = resolveCityId(conn, addr.getCity());
            int stateId = resolveStateId(conn, addr.getState());
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO addresses (empid, street, cityID, stateID, zip) VALUES (?, ?, ?, ?, ?) "
                  + "ON DUPLICATE KEY UPDATE street = VALUES(street), cityID = VALUES(cityID), "
                  + "stateID = VALUES(stateID), zip = VALUES(zip)")) {
                ps.setInt(1, empId);
                ps.setString(2, addr.getStreet().trim());
                ps.setInt(3, cityId);
                ps.setInt(4, stateId);
                ps.setString(5, addr.getZip().trim());
                ps.executeUpdate();
            }
        }

        Demographics demo = emp.getDemographics();
        if (demo != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO demographics (empid, DOB, mobile_phone, emergency_contact_name, "
                  + "emergency_contact_mobile) VALUES (?, ?, ?, ?, ?) "
                  + "ON DUPLICATE KEY UPDATE DOB = VALUES(DOB), mobile_phone = VALUES(mobile_phone), "
                  + "emergency_contact_name = VALUES(emergency_contact_name), "
                  + "emergency_contact_mobile = VALUES(emergency_contact_mobile)")) {
                ps.setInt(1, empId);
                setDate(ps, 2, demo.getDob());
                setString(ps, 3, demo.getMobilePhone());
                setString(ps, 4, demo.getEmergencyContactName());
                setString(ps, 5, demo.getEmergencyContactMobile());
                ps.executeUpdate();
            }
        }

        if (emp.getJobTitle() != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO employee_job_titles (empid, job_title_id) VALUES (?, ?) "
                  + "ON DUPLICATE KEY UPDATE job_title_id = VALUES(job_title_id)")) {
                ps.setInt(1, empId);
                ps.setInt(2, emp.getJobTitle().getJobTitleId());
                ps.executeUpdate();
            }
        }

        if (emp.getDivision() != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO employee_division (empid, div_ID) VALUES (?, ?) "
                  + "ON DUPLICATE KEY UPDATE div_ID = VALUES(div_ID)")) {
                ps.setInt(1, empId);
                ps.setInt(2, emp.getDivision().getDivisionId());
                ps.executeUpdate();
            }
        }
    }

    /** Finds the city by name, adding it to the cities table if it is new (no duplicate city names). */
    private int resolveCityId(Connection conn, City city) throws SQLException {
        String name = city.getName().trim();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT cityID FROM cities WHERE city_name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO cities (city_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private int resolveStateId(Connection conn, State state) throws SQLException {
        if (state.getStateId() != null) {
            return state.getStateId();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT stateID FROM states WHERE state_abbr = ?")) {
            ps.setString(1, state.getAbbreviation().trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Unknown state " + state.getAbbreviation());
    }
}
