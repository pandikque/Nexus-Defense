
package test;

import controller.GameController;
import model.Player;

public class TestGameOver {

    public static void main(String[] args) {

        // Menggunakan player yang sudah terdaftar di database
        Player player = new Player(1, "PlayerTest");

        GameController gameController = new GameController(player);

        System.out.println("=== TEST GAME OVER ===");
        System.out.println("Username: " + player.getUsername());
        System.out.println("HP Nexus awal: "
                + gameController.getGameManager()
                    .getNexusCore().getHp());

        gameController.startGame();

        int iterations = 0;
        int maxIterations = 10000;

        // Simulasi sampai Nexus hancur
        while (!gameController.isGameOver()
                && iterations < maxIterations) {

            gameController.update(0.1);
            iterations++;
        }

        System.out.println("\n=== HASIL TEST ===");
        System.out.println("Game Over: "
                + gameController.isGameOver());
        System.out.println("HP Nexus akhir: "
                + gameController.getGameManager()
                    .getNexusCore().getHp());
        System.out.println("Score akhir: " + player.getScore());
        System.out.println("Wave terakhir: "
                + gameController.getGameManager()
                    .getWaveManager().getCurrentWave());
        System.out.println("Jumlah iterasi: " + iterations);
    }
}
