package server.database;

import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:users.db";

    public static void initialize() {
        try (Connection conn = DriverManager.getConnection(URL)) {

            // Spaltenname "password" ist ok – wir speichern dort jetzt den HASH
            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL" +
                    ");";

            conn.createStatement().execute(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean registerUser(String user, String pass) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            //Passwort hashen
            String hashedPass = HashUtil.hash(pass);

            pstmt.setString(1, user);
            pstmt.setString(2, hashedPass);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            return false; // User existiert wahrscheinlich schon
        }
    }

    public static boolean checkLogin(String user, String pass) {
        String sql = "SELECT password FROM users WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return false; // User existiert nicht
                }

                String storedHash = rs.getString("password");
                String inputHash = HashUtil.hash(pass);

                return storedHash.equals(inputHash);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
