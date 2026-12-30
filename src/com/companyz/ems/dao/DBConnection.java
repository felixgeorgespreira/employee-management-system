package com.companyz.ems.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates connections to the employeeData MySQL database using the settings in
 * db.properties (db.url, db.user, db.password). No password is hard-coded in the source.
 */
public class DBConnection implements ConnectionProvider {
    public static final String FILE_NAME = "db.properties";

    private final String url;
    private final String user;
    private final String password;
    private final String source;

    /** Reads the settings from the given file. */
    public DBConnection(String propertiesFile) throws IOException {
        this(readFile(new File(propertiesFile)), propertiesFile);
    }

    private DBConnection(Properties props, String source) throws IOException {
        this.url = required(props, "db.url");
        this.user = required(props, "db.user");
        this.password = props.getProperty("db.password", "");
        this.source = source;
    }

    /**
     * Finds db.properties so the app works however it is started:
     * 1. the current folder (when run from run.sh / run.bat),
     * 2. the folder the .jar file is in (when the .jar is double-clicked),
     * 3. a copy packaged inside the .jar.
     */
    public static DBConnection locate() throws IOException {
        File inWorkingDir = new File(FILE_NAME);
        if (inWorkingDir.isFile()) {
            return new DBConnection(readFile(inWorkingDir), inWorkingDir.getAbsolutePath());
        }
        File besideJar = besideJar();
        if (besideJar != null && besideJar.isFile()) {
            return new DBConnection(readFile(besideJar), besideJar.getAbsolutePath());
        }
        try (InputStream in = DBConnection.class.getResourceAsStream("/" + FILE_NAME)) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                return new DBConnection(props, FILE_NAME + " (inside the .jar)");
            }
        }
        throw new IOException(FILE_NAME + " was not found next to the app or inside it");
    }

    private static File besideJar() {
        try {
            File location = new File(DBConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File folder = location.isFile() ? location.getParentFile() : location;
            return folder == null ? null : new File(folder, FILE_NAME);
        } catch (Exception e) {
            return null;
        }
    }

    private static Properties readFile(File file) throws IOException {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        }
        return props;
    }

    private static String required(Properties props, String key) throws IOException {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IOException("Missing '" + key + "' in " + FILE_NAME);
        }
        return value.trim();
    }

    /** Where the settings were read from (shown in error messages). */
    public String getSource() {
        return source;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
