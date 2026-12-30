-- ============================================================
-- Optional (PT-4): a limited MySQL user for the application so it
-- does not run as root. Change the password, then put the same
-- user/password in db.properties. Run as root.
-- ============================================================

CREATE USER IF NOT EXISTS 'ems_app'@'localhost' IDENTIFIED BY 'ChangeThisPassword!1';
GRANT SELECT, INSERT, UPDATE, DELETE ON employeeData.* TO 'ems_app'@'localhost';
FLUSH PRIVILEGES;
