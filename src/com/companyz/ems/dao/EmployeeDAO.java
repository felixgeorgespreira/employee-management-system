package com.companyz.ems.dao;

import com.companyz.ems.model.Employee;
import com.companyz.ems.model.SalaryChange;
import com.companyz.ems.model.SearchCriteria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Data access for employees and their 3NF child rows. */
public interface EmployeeDAO {
    Optional<Employee> findById(int empId);

    /** Search by name, DOB, SSN or empid. If onlyEmpId is not null, results are limited to that employee. */
    List<Employee> search(SearchCriteria criteria, Integer onlyEmpId);

    /** Inserts the employee and all child rows in one transaction; returns the generated empid. */
    int insert(Employee employee);

    /** Updates the employee and all child rows in one transaction; returns false if the empid does not exist. */
    boolean update(Employee employee);

    /** Deletes the employee and every dependent row in one transaction; returns false if not found. */
    boolean delete(int empId);

    boolean ssnExists(String ssn, Integer excludeEmpId);

    List<Employee> findBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary);

    /** Raises every salary between min and max (inclusive) by pct percent; returns the changes made. */
    List<SalaryChange> updateSalaryInRange(BigDecimal minSalary, BigDecimal maxSalary, BigDecimal pct);

    List<Employee> findHiredBetween(LocalDate from, LocalDate to);

    /** All employees ordered by job title, then last name. */
    List<Employee> findAllOrderByJobTitle();
}
