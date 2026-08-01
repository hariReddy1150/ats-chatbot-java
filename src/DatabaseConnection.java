import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Holds the single shared JDBC connection. The private constructor prevents
 * anyone from instantiating this class -- it's used purely through its
 * static method, a common pattern for a small utility/connection holder.
 */
public class DatabaseConnection {

    // ---- change these to match your local MySQL setup ----
    private static final String URL = "jdbc:mysql://localhost:3306/ats_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Your_Password";

    private static Connection connection;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
}
