package com.companyz.ems.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A full-time employee. Holds the employees row plus the related 3NF data
 * (address, demographics) and the job title / division lookups.
 */
public class Employee {
    private Integer empId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate hireDate;
    private BigDecimal salary;
    private String ssn;
    private Address address;
    private Demographics demographics;
    private JobTitle jobTitle;
    private Division division;

    public Employee() { }

    public Integer getEmpId() { return empId; }
    public void setEmpId(Integer empId) { this.empId = empId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public Demographics getDemographics() { return demographics; }
    public void setDemographics(Demographics demographics) { this.demographics = demographics; }
    public JobTitle getJobTitle() { return jobTitle; }
    public void setJobTitle(JobTitle jobTitle) { this.jobTitle = jobTitle; }
    public Division getDivision() { return division; }
    public void setDivision(Division division) { this.division = division; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** SSN with only the last 4 digits visible, e.g. ***-**-1234. */
    public String getMaskedSsn() {
        if (ssn == null || ssn.length() < 4) {
            return "***-**-****";
        }
        return "***-**-" + ssn.substring(ssn.length() - 4);
    }
}
