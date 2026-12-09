
package test;

import dao.ScoreDAO;
import model.Score;

import java.sql.SQLException;
import java.util.List;

public class TestLeaderboard {

    public static void main(String[] args) {

        ScoreDAO scoreDAO = new ScoreDAO();

        System.out.println("=== TEST LEADERBOARD ===");

        try {
            List<Score> leaderboard = scoreDAO.getLeaderboard();

            if (leaderboard.isEmpty()) {
                System.out.println("Leaderboard masih kosong.");
            } else {
                int rank = 1;

                for (Score score : leaderboard) {
                    System.out.println("-------------------------");
                    System.out.println("Rank: " + rank);
                    System.out.println("Username: " + score.getUsername());
                    System.out.println("Score: " + score.getScore());
                    System.out.println("Wave: " + score.getWaveReached());

                    rank++;
                }
            }

            System.out.println("-------------------------");
            System.out.println("Total data: " + leaderboard.size());

        } catch (SQLException e) {
            System.out.println("Gagal mengambil leaderboard!");
            e.printStackTrace();
        }
    }
}
