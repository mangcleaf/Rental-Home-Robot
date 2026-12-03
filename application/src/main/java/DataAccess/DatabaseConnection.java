package DataAccess;
import java.sql.*;

/* Very similar implementation used from GRS.java in Lab 3 */
public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:../database/Rental-Home-Robot-CH4.db";
    public static Connection conn = null;

    
    public static Connection initializeDB() {
        try {
            Class.forName("org.sqlite.JDBC");

            conn = DriverManager.getConnection(DB_URL);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("Database connected successfully!");

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Database connection failed.");
            e.printStackTrace();
        }

        return conn;
    }


    public static void closeDatabase() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }




}
