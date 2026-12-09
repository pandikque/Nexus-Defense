
package test;

import dao.ScoreDAO;
import model.Score;

import java.sql.SQLException;
import java.util.List;

public class TestScoreHistory {

    public static void main(String[] args) {

        ScoreDAO scoreDAO = new ScoreDAO();

        // ID pemain yang sudah terdaftar di database
        int playerId = 1;

        System.out.println("=== TEST SCORE HISTORY ===");
        System.out.println("Player ID: " + playerId);

        try {
            List<Score> scores = scoreDAO.getPlayerScores(playerId);

            if (scores.isEmpty()) {
                System.out.println("Belum ada riwayat skor.");
            } else {
                for (Score score : scores) {
                    System.out.println("-------------------------");
                    System.out.println("Score ID: " + score.getScoreId());
                    System.out.println("Username: " + score.getUsername());
                    System.out.println("Score: " + score.getScore());
                    System.out.println("Wave: " + score.getWaveReached());
                    System.out.println("Tanggal: " + score.getCreatedAt());
                }
            }

            System.out.println("-------------------------");
            System.out.println("Total riwayat: " + scores.size());

        } catch (SQLException e) {
            System.out.println("Gagal mengambil riwayat skor!");
            e.printStackTrace();
        }
    }
}
