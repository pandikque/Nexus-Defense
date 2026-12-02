
package dao;

import java.sql.SQLException;
import java.util.List;

import model.Score;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class TestScoreDAO {

    public static void main(String[] args) {

        ScoreDAO scoreDAO = new ScoreDAO();

        try {

            // Menyimpan skor pemain ID 1
            boolean saved = scoreDAO.saveScore(1, 1500, 3);

            if (saved) {
                System.out.println("Skor berhasil disimpan!");
            }

            // Mengambil skor tertinggi
            int highestScore = scoreDAO.getHighestScore(1);

            System.out.println("\nSkor tertinggi: " + highestScore);

            // Mengambil riwayat skor
            List<Score> scores = scoreDAO.getPlayerScores(1);

            System.out.println("\nRiwayat skor:");

            for (Score score : scores) {
                System.out.println(
                    "Skor: " + score.getScore()
                    + " | Wave: " + score.getWaveReached()
                );
            }

            // Mengambil leaderboard
            List<Score> leaderboard = scoreDAO.getLeaderboard();

            System.out.println("\n=== LEADERBOARD ===");

            for (Score score : leaderboard) {
                System.out.println(
                    score.getUsername()
                    + " | Score: " + score.getScore()
                    + " | Wave: " + score.getWaveReached()
                );
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan database!");
            e.printStackTrace();
        }
    }
}

