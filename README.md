# Company Z Employee Management System

A Java Swing desktop application for employee records, payroll reporting, and HR administration, backed by MySQL through JDBC.

Developed as a **CSC 3350 Software Development group project at Georgia State University**. This repository preserves a portfolio copy of the team project; it is not presented as a solo project. Original team repository: https://github.com/thekvector/Software-Dev-Class-Project (access may be restricted).

## Features

- HR administrator and employee roles with service-layer access checks.
- Create, search, edit, and delete employee records.
- Search by name, birth date, SSN, or employee ID.
- Validate employee details and report input errors.
- Manage job titles, divisions, addresses, demographics, and emergency contacts.
- Apply percentage salary increases within a selected salary range.
- Report payroll totals by job title or division.
- View new hires, employees grouped by job title, and employee pay history.
- Restrict employee users to their own records and mask SSNs in their information view.
- Lock accounts for 15 minutes after five failed login attempts.

## Technology and structure

| Area | Implementation |
| --- | --- |
| Language | Java 17+ |
| Desktop UI | Swing |
| Database | MySQL, JDBC, MySQL Connector/J |
| Design | UI, service, DAO, model, and exception layers |
| Schema | Employee, payroll, organizational, demographic, address, and account tables |

- `src/com/companyz/ems/ui/`: screens, forms, navigation, and theme.
- `src/com/companyz/ems/service/`: authentication, validation, salary, employee, and report operations.
- `src/com/companyz/ems/dao/`: DAO interfaces, JDBC implementations, and connection configuration.
- `src/com/companyz/ems/model/`: application domain objects.
- `src/com/companyz/ems/exception/`: application exceptions.
- `sql/`: schema and classroom fixture/demo scripts.
- `tools/RunSql.java`: helper for loading SQL files into a configured database.

The entry point wires the layers together: Swing screens use services, services use DAO interfaces, and MySQL DAO implementations execute database operations.

## Local setup

### Requirements

- JDK 17 or newer with `java` and `javac` on PATH.
- Your own MySQL development database.
- MySQL Connector/J `mysql-connector-j-9.1.0.jar` in the `lib/` directory. Obtain the driver from the official MySQL Connector/J distribution at https://dev.mysql.com/downloads/connector/j/. If using a different version, update the driver filename in the launch/build commands.

### Configure your database

In PowerShell, from the repository root:

```powershell
Copy-Item db.properties.example db.properties
```

Edit the local file with your database URL, username, and password:

```properties
db.url=jdbc:mysql://localhost:3306/employeeData
db.user=your_local_user
db.password=your_local_password
```

`db.properties` is ignored by Git. The original shared database settings and packaged binaries are excluded from this repository.

### Initialize an isolated demo database

```powershell
java -cp lib/mysql-connector-j-9.1.0.jar tools/RunSql.java db.properties sql/01_schema.sql sql/02_test_fixture.sql sql/03_demo_data.sql
```

Use these scripts only on a disposable development database. The fixture resets classroom test employees and accounts, and the optional demo script adds sample employees. The SQL helper prints individual statement errors; check its output rather than relying only on its exit code.

Fixture-only accounts are documented in `sql/02_test_fixture.sql`. These are classroom demo credentials; use them only with your own isolated demo database. No live shared database connection is provided.

`sql/04_app_db_user.sql` optionally creates a limited local application user; replace its example password before use.

### Run from source

Windows:

```powershell
.\run.bat
```

macOS/Linux:

```bash
sh run.sh
```

The app checks the database connection before displaying the login screen. Launching requires a configured database and the JDBC driver.

### Compile without connecting to a database

```powershell
javac -encoding UTF-8 --release 17 -d out -sourcepath src src/com/companyz/ems/Main.java
```

### Optional executable JAR

On macOS/Linux, after placing the JDBC driver in `lib/`:

```bash
sh build-jar.sh
java -jar EmployeeManagementSystem.jar
```

The build script packages application and driver classes. Keep your local `db.properties` beside the JAR; the publishing build does not embed database credentials. Generated JARs and build output are ignored by Git.

## Scope and validation

This is an educational desktop project, not a production HR platform. The repository contains the original classroom schema and fixture/demo data, without a live database export. Keep real employee information out of demos and screenshots.

The available source does not include an automated test suite. Compilation can be verified without connecting to MySQL; database integration and UI behavior require a separate local setup.

## Attribution

Credit belongs to the CSC 3350 project team. The existing package structure and team source are preserved. This portfolio copy removes shared connection credentials and prebuilt packages, and adds reproducible local setup instructions. No new license is asserted over the team's work.
