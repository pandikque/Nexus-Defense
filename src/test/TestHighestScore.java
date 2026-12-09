
package test;

import dao.ScoreDAO;
import java.sql.SQLException;

public class TestHighestScore {

    public static void main(String[] args) {

        ScoreDAO scoreDAO = new ScoreDAO();

        int playerId = 1;

        System.out.println("=== TEST HIGHEST SCORE ===");

        try {
            int highestScore = scoreDAO.getHighestScore(playerId);

            System.out.println("Player ID: " + playerId);
            System.out.println("Highest Score: " + highestScore);

        } catch (SQLException e) {
            System.out.println("Gagal mengambil skor tertinggi!");
            e.printStackTrace();
        }
    }
}
