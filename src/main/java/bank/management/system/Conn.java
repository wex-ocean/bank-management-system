package bank.management.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conn {

    private static final String URL = System.getenv().getOrDefault(
            "BMS_DB_URL", "jdbc:mysql://localhost:3306/bank_management_system");
    private static final String USER = System.getenv().getOrDefault("BMS_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("BMS_DB_PASSWORD", "#Oceean00");

    private Conn() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}