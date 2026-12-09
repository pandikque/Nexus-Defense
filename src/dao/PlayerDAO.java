
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import database.DatabaseConnection;
import model.Player;
import exception.InvalidPlayerException;
import exception.DataAccessException;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class PlayerDAO {

    // Menambahkan pemain baru
    public Player addPlayer(String username) throws SQLException {

        String sql = "INSERT INTO players (username) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, username);
            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {

                if (result.next()) {
                    int playerId = result.getInt(1);

                    return new Player(playerId, username, 500);
                }
            }
        }

        return null;
    }

    // Mengambil pemain berdasarkan ID
    public Player getPlayerById(int playerId) throws SQLException {

        String sql = "SELECT * FROM players WHERE player_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new Player(
                        result.getInt("player_id"),
                        result.getString("username"),
                        result.getInt("credits")
                    );
                }
            }
        }

        return null;
    }

    // Mengambil pemain berdasarkan username
    public Player getPlayerByUsername(String username) throws SQLException {

        String sql = "SELECT * FROM players WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new Player(
                        result.getInt("player_id"),
                        result.getString("username"),
                        result.getInt("credits")
                    );
                }
            }
        }

        return null;
    }

    // Memperbarui credit pemain
    public boolean updateCredits(int playerId, int credits)
        throws SQLException {

        if (playerId <= 0 || credits < 0) {
            return false;
        }

        String sql = "UPDATE players SET credits = ? WHERE player_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, credits);
            statement.setInt(2, playerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Mengambil seluruh profil untuk fitur pengelolaan pemain.
    public java.util.List<Player> getAllPlayers() throws SQLException {
        java.util.List<Player> players = new java.util.ArrayList<>();
        String sql = "SELECT player_id, username, credits FROM players ORDER BY username";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                players.add(new Player(result.getInt("player_id"),
                        result.getString("username"), result.getInt("credits")));
            }
        }
        return players;
    }

    public boolean updateUsername(int playerId, String username) throws SQLException {
        if (playerId <= 0 || username == null || username.trim().isEmpty()
                || username.trim().length() > 50) return false;
        String sql = "UPDATE players SET username = ? WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setInt(2, playerId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deletePlayer(int playerId) throws SQLException {
        if (playerId <= 0) return false;
        String sql = "DELETE FROM players WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            return statement.executeUpdate() > 0;
        }
    }

    public Player findPlayerOrThrow(String username)
            throws InvalidPlayerException, DataAccessException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidPlayerException("Username wajib diisi.");
        }
        try {
            Player player = getPlayerByUsername(username.trim());
            if (player == null) {
                throw new InvalidPlayerException("Profil pemain tidak ditemukan.");
            }
            return player;
        } catch (SQLException ex) {
            throw new DataAccessException("Database tidak dapat diakses.", ex);
        }
    }

}

