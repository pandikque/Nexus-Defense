
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/nexus_defense";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Membuat koneksi ke database
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }
}
