import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            System.getenv().getOrDefault(
                    "INVENTORY_DB_URL",
                    "jdbc:oracle:thin:@//localhost:1521/XEPDB1"
            );

    private static final String USERNAME =
            System.getenv().getOrDefault(
                    "INVENTORY_DB_USER",
                    "INVENTORY_USER"
            );

    private static final String PASSWORD =
            System.getenv("INVENTORY_DB_PASSWORD");

    public static Connection getConnection() throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException(
                    "Please set the INVENTORY_DB_PASSWORD environment variable."
            );
        }

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}