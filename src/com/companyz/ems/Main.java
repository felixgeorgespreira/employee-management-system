package com.companyz.ems;

import com.companyz.ems.dao.ConnectionProvider;
import com.companyz.ems.dao.DBConnection;
import com.companyz.ems.dao.EmployeeDAO;
import com.companyz.ems.dao.MySQLEmployeeDAO;
import com.companyz.ems.dao.MySQLLookupDAO;
import com.companyz.ems.dao.MySQLPayrollDAO;
import com.companyz.ems.dao.MySQLUserAccountDAO;
import com.companyz.ems.service.AuthService;
import com.companyz.ems.service.EmployeeService;
import com.companyz.ems.service.EmployeeValidator;
import com.companyz.ems.service.ReportService;
import com.companyz.ems.service.SalaryService;
import com.companyz.ems.ui.AppContext;
import com.companyz.ems.ui.LoginUI;
import com.companyz.ems.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point. Wires the layers together (UI -> Service -> DAO -> MySQL) and shows the login screen.
 * Usage: java -cp out:lib/mysql-connector-j-9.1.0.jar com.companyz.ems.Main [path/to/db.properties]
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        // macOS only: dark window title bars (ignored on Windows/Linux). Must be set before any window opens.
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");
        String propertiesFile = args.length > 0 ? args[0] : null;
        SwingUtilities.invokeLater(() -> start(propertiesFile));
    }

    private static void start(String propertiesFile) {
        Theme.apply();

        ConnectionProvider db;
        try {
            db = propertiesFile != null ? new DBConnection(propertiesFile) : DBConnection.locate();
            try (Connection test = db.getConnection()) {
                test.isValid(2);
            }
        } catch (IOException | SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the employeeData database.\n" + e.getMessage()
                            + "\n\nCheck your internet connection and the db.properties settings."
                            + "\nIf it still fails, the Aiven database may be powered off.",
                    "Employee Management System", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        EmployeeDAO employeeDao = new MySQLEmployeeDAO(db);
        AuthService auth = new AuthService(new MySQLUserAccountDAO(db));
        AppContext app = new AppContext(
                auth,
                new EmployeeService(employeeDao, new MySQLLookupDAO(db), auth, new EmployeeValidator()),
                new SalaryService(employeeDao, auth),
                new ReportService(new MySQLPayrollDAO(db), employeeDao, auth));

        new LoginUI(app).setVisible(true);
    }
}
