
package test;

import controller.GameController;
import model.Player;

public class TestGameManager {

    

    public static void main(String[] args) {

        // Membuat player
        Player player = new Player(1, "TestPlayer");

        // Membuat game controller
        GameController gameController = new GameController(player);

        // Memulai permainan
        gameController.startGame();

        System.out.println("=== TEST ROCKET LAUNCHER ===");
        System.out.println("Username: " + player.getUsername());
        System.out.println("Credits awal: " + player.getCredits());
        System.out.println("Score awal: " + player.getScore());
        System.out.println("Wave awal: " + gameController.getGameManager().getWaveManager().getCurrentWave());

        // Membeli RocketLauncher
        boolean purchased = gameController.buyTower(
            "RocketLauncher", 100, 100
        );

        System.out.println("Pembelian RocketLauncher: " + purchased);

        // Simulasi selama 30 detik
        for (int i = 0; i < 300; i++) {
            gameController.update(0.1);
        }

        // Menampilkan hasil simulasi
        System.out.println("\n=== HASIL SIMULASI ===");
        System.out.println("Credits akhir: " + player.getCredits());
        System.out.println("Score akhir: " + player.getScore());

        System.out.println(
            "HP Nexus: "
            + gameController.getGameManager().getNexusCore().getHp()
        );

        System.out.println(
            "Jumlah musuh tersisa: "
            + gameController.getGameManager()
                .getWaveManager().getEnemies().size()
        );

        System.out.println(
            "Jumlah tower: "
            + gameController.getTowerController().getTowers().size()
        );

        System.out.println(
            "Wave akhir: "
            + gameController.getGameManager()
                .getWaveManager().getCurrentWave()
        );

        

        System.out.println(
            "Musuh belum di-spawn: "
            + gameController.getGameManager()
                .getWaveManager().getEnemiesToSpawn()
        );
    }
}
