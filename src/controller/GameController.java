
package controller;

import manager.GameManager;
import model.Player;

public class GameController {

    private GameManager gameManager;
    private TowerController towerController;

    // Constructor
    public GameController(Player player) {

        gameManager = new GameManager(player);
        towerController = new TowerController(player);
    }

    // Memulai permainan
    public void startGame() {
        gameManager.startGame();
    }

    // Memperbarui permainan
    public void update(double deltaTime) {

        gameManager.update(
            deltaTime,
            towerController.getTowers()
        );
    }

    // Membeli tower
    public boolean buyTower(
            String towerType, double x, double y) {

        return towerController.buyTower(
            towerType, x, y
        );
    }

    // Mengambil GameManager
    public GameManager getGameManager() {
        return gameManager;
    }

    // Mengambil TowerController
    public TowerController getTowerController() {
        return towerController;
    }

    // Memeriksa status Game Over
    public boolean isGameOver() {
        return gameManager.isGameOver();
    }
}
