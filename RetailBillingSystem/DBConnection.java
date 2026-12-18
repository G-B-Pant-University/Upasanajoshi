import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            System.getenv().getOrDefault(
        "DB_URL",
        "jdbc:mysql://db:3306/retail_billing");

    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");;
    private static final String PASSWORD = System.getenv("DB_PASSWORD");;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {
        try (Connection con = getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}