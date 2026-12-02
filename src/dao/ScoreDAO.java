
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;
import model.Score;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class ScoreDAO {

    // Menyimpan skor pemain
    public boolean saveScore(int playerId, int score, int waveReached)
            throws SQLException {

        if (playerId <= 0 || score < 0 || waveReached < 0) {
            return false;
        }

        String sql = "INSERT INTO scores (player_id, score, wave_reached) "
                   + "VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerId);
            statement.setInt(2, score);
            statement.setInt(3, waveReached);

            return statement.executeUpdate() > 0;
        }
    }

    // Mengambil riwayat skor pemain
    public List<Score> getPlayerScores(int playerId) throws SQLException {

        List<Score> scores = new ArrayList<>();

        String sql = "SELECT s.*, p.username "
                   + "FROM scores s "
                   + "JOIN players p ON s.player_id = p.player_id "
                   + "WHERE s.player_id = ? "
                   + "ORDER BY s.created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Score score = new Score(
                        result.getInt("score_id"),
                        result.getInt("player_id"),
                        result.getString("username"),
                        result.getInt("score"),
                        result.getInt("wave_reached"),
                        result.getTimestamp("created_at")
                    );

                    scores.add(score);
                }
            }
        }

        return scores;
    }

    // Mengambil skor tertinggi pemain
    public int getHighestScore(int playerId) throws SQLException {

        String sql = "SELECT MAX(score) AS highest_score "
                   + "FROM scores WHERE player_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("highest_score");
                }
            }
        }

        return 0;
    }

    // Mengambil 10 besar leaderboard
    public List<Score> getLeaderboard() throws SQLException {

        List<Score> leaderboard = new ArrayList<>();

        String sql = "SELECT s.*, p.username "
                   + "FROM scores s "
                   + "JOIN players p ON s.player_id = p.player_id "
                   + "ORDER BY s.score DESC "
                   + "LIMIT 10";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Score score = new Score(
                    result.getInt("score_id"),
                    result.getInt("player_id"),
                    result.getString("username"),
                    result.getInt("score"),
                    result.getInt("wave_reached"),
                    result.getTimestamp("created_at")
                );

                leaderboard.add(score);
            }
        }

        return leaderboard;
    }
}
