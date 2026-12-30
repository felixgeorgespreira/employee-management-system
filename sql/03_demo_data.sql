-- ============================================================
-- Extra employees for the video demo (empid 9101-9112) so the
-- reports have more than a handful of rows. Optional; run after
-- 02_test_fixture.sql. Safe to re-run.
-- ============================================================

USE employeeData;

DELETE FROM payroll             WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM employee_job_titles WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM employee_division   WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM addresses           WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM demographics        WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM user_accounts       WHERE empid BETWEEN 9101 AND 9199;
DELETE FROM employees           WHERE empid BETWEEN 9101 AND 9199;

INSERT IGNORE INTO job_titles (job_title_id, job_title) VALUES
    (905, 'Accountant'), (906, 'Recruiter'), (907, 'QA Engineer');

INSERT INTO employees (empid, Fname, Lname, email, HireDate, Salary, SSN) VALUES
    (9101, 'Frank',  'Foster',   'frank.foster@companyz.com',   '2018-04-02',  88000.00, '900-01-9101'),
    (9102, 'Grace',  'Green',    'grace.green@companyz.com',    '2022-08-22',  72500.00, '900-01-9102'),
    (9103, 'Hector', 'Hall',     'hector.hall@companyz.com',    '2024-01-08',  54000.00, '900-01-9103'),
    (9104, 'Irene',  'Ingram',   'irene.ingram@companyz.com',   '2025-05-19',  66000.00, '900-01-9104'),
    (9105, 'Jamal',  'Jones',    'jamal.jones@companyz.com',    '2026-06-01', 102000.00, '900-01-9105'),
    (9106, 'Kara',   'Kim',      'kara.kim@companyz.com',       '2026-09-14',  58000.00, '900-01-9106'),
    (9107, 'Luis',   'Lopez',    'luis.lopez@companyz.com',     '2017-11-27',  95000.00, '900-01-9107'),
    (9108, 'Maya',   'Moore',    'maya.moore@companyz.com',     '2023-03-13',  61000.00, '900-01-9108'),
    (9109, 'Nate',   'Nguyen',   'nate.nguyen@companyz.com',    '2020-02-03',  79000.00, '900-01-9109'),
    (9110, 'Olivia', 'Owens',    'olivia.owens@companyz.com',   '2026-10-05',  52000.00, '900-01-9110'),
    (9111, 'Paul',   'Patel',    'paul.patel@companyz.com',     '2016-06-20', 110000.00, '900-01-9111'),
    (9112, 'Quinn',  'Ramirez',  'quinn.ramirez@companyz.com',  '2025-12-01',  69000.00, '900-01-9112');

INSERT INTO employee_job_titles (empid, job_title_id) VALUES
    (9101, 901), (9102, 905), (9103, 907), (9104, 906), (9105, 904), (9106, 907),
    (9107, 901), (9108, 903), (9109, 905), (9110, 906), (9111, 904), (9112, 901);

INSERT INTO employee_division (empid, div_ID) VALUES
    (9101, 901), (9102, 903), (9103, 901), (9104, 902), (9105, 901), (9106, 901),
    (9107, 901), (9108, 903), (9109, 903), (9110, 902), (9111, 902), (9112, 901);

INSERT INTO addresses (empid, street, cityID, stateID, zip)
SELECT v.empid, v.street, c.cityID, s.stateID, v.zip
FROM (SELECT 9101 empid, '12 Ponce de Leon Ave' street, 'Atlanta' city, 'GA' st, '30308' zip
      UNION ALL SELECT 9102, '8 Church St',        'Marietta',   'GA', '30060'
      UNION ALL SELECT 9103, '41 Clairmont Ave',   'Decatur',    'GA', '30030'
      UNION ALL SELECT 9104, '77 Bull St',         'Savannah',   'GA', '31401'
      UNION ALL SELECT 9105, '1900 5th Ave N',     'Birmingham', 'AL', '35203'
      UNION ALL SELECT 9106, '230 Peachtree St',   'Atlanta',    'GA', '30303'
      UNION ALL SELECT 9107, '15 Roswell St',      'Marietta',   'GA', '30060'
      UNION ALL SELECT 9108, '9 Sycamore St',      'Decatur',    'GA', '30030'
      UNION ALL SELECT 9109, '600 W Peachtree St', 'Atlanta',    'GA', '30308'
      UNION ALL SELECT 9110, '3 Abercorn St',      'Savannah',   'GA', '31401'
      UNION ALL SELECT 9111, '55 Decatur St',      'Atlanta',    'GA', '30303'
      UNION ALL SELECT 9112, '210 2nd Ave S',      'Birmingham', 'AL', '35233') v
JOIN cities c ON c.city_name = v.city
JOIN states s ON s.state_abbr = v.st;

INSERT INTO demographics (empid, DOB, mobile_phone, emergency_contact_name, emergency_contact_mobile) VALUES
    (9101, '1984-02-11', '404-555-1101', 'Nina Foster',   '404-555-1102'),
    (9102, '1992-07-29', '770-555-1201', 'Owen Green',    '770-555-1202'),
    (9103, '1998-12-03', '404-555-1301', 'Rosa Hall',     '404-555-1302'),
    (9104, '1991-04-17', '912-555-1401', 'Ian Ingram',    '912-555-1402'),
    (9105, '1980-09-09', '205-555-1501', 'Dana Jones',    '205-555-1502'),
    (9106, '1999-01-25', '404-555-1601', 'Min Kim',       '404-555-1602'),
    (9107, '1983-05-05', '770-555-1701', 'Eva Lopez',     '770-555-1702'),
    (9108, '1994-10-14', '404-555-1801', 'Ray Moore',     '404-555-1802'),
    (9109, '1989-08-21', '404-555-1901', 'Linh Nguyen',   '404-555-1902'),
    (9110, '2000-03-30', '912-555-2001', 'Beth Owens',    '912-555-2002'),
    (9111, '1976-12-12', '404-555-2101', 'Raj Patel',     '404-555-2102'),
    (9112, '1996-06-06', '205-555-2201', 'Cruz Ramirez',  '205-555-2202');

INSERT INTO payroll (pay_date, earnings, fed_tax, fed_med, fed_SS, state_tax, retire_401k, health_care, empid)
SELECT d.pay_date,
       ROUND(e.Salary / 12, 2),
       ROUND(e.Salary / 12 * 0.12, 2),
       ROUND(e.Salary / 12 * 0.0145, 2),
       ROUND(e.Salary / 12 * 0.062, 2),
       ROUND(e.Salary / 12 * 0.0549, 2),
       ROUND(e.Salary / 12 * 0.04, 2),
       150.00,
       e.empid
FROM employees e
CROSS JOIN (SELECT DATE('2026-09-30') pay_date UNION ALL SELECT '2026-10-31' UNION ALL SELECT '2026-11-30') d
WHERE e.empid BETWEEN 9101 AND 9112 AND e.HireDate <= d.pay_date;
