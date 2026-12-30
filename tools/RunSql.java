import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Runs .sql files against the database in db.properties, so no MySQL client is needed.
 * Usage: java -cp lib/mysql-connector-j-9.1.0.jar tools/RunSql.java db.properties sql/01_schema.sql ...
 * Statements end with ';' at the end of a line. Errors are printed and the run continues.
 */
public class RunSql {
    public static void main(String[] args) throws Exception {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(args[0])) {
            p.load(in);
        }
        // connect to the server without choosing a database, so 01_schema.sql can create it
        String url = p.getProperty("db.url").replaceFirst("(//[^/]+)/[^?]*", "$1/");
        int failures = 0;
        try (Connection conn = DriverManager.getConnection(url, p.getProperty("db.user"), p.getProperty("db.password"));
             Statement st = conn.createStatement()) {
            for (int i = 1; i < args.length; i++) {
                System.out.println("== " + args[i]);
                StringBuilder sql = new StringBuilder();
                for (String line : Files.readAllLines(Paths.get(args[i]))) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                        continue;
                    }
                    sql.append(line).append('\n');
                    if (trimmed.endsWith(";")) {
                        String stmt = sql.toString().trim();
                        stmt = stmt.substring(0, stmt.length() - 1);
                        sql.setLength(0);
                        try {
                            boolean rs = st.execute(stmt);
                            if (!rs) {
                                System.out.println("   ok (" + st.getUpdateCount() + ")  " + firstLine(stmt));
                            } else {
                                System.out.println("   ok  " + firstLine(stmt));
                            }
                        } catch (SQLException e) {
                            failures++;
                            System.out.println("   ERROR " + e.getErrorCode() + ": " + e.getMessage() + "  <- " + firstLine(stmt));
                        }
                    }
                }
            }
        }
        System.out.println(failures == 0 ? "Done, no errors." : "Done with " + failures + " error(s).");
    }

    private static String firstLine(String s) {
        String line = s.split("\n")[0];
        return line.length() > 80 ? line.substring(0, 80) + "…" : line;
    }
}
