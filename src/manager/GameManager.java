
package manager;

import java.util.List;
import java.util.Iterator;
import java.sql.SQLException;

import model.Tower;
import model.Player;
import model.NexusCore;
import model.Enemy;
import model.PathLayout;

import dao.ScoreDAO;

public class GameManager {

    private Player player;
    private NexusCore nexusCore;

    private WaveManager waveManager;
    private EconomyManager economyManager;
    private CollisionManager collisionManager;
    private ScoreDAO scoreDAO;

    private boolean gameOver;
    private boolean scoreSaveAttempted;

    // Constructor
    public GameManager(Player player) {
        this(player, "Normal");
    }

    public GameManager(Player player, String difficulty) {

        if (player == null) {
            throw new IllegalArgumentException(
                "Player tidak boleh null"
            );
        }

        this.player = player;

        nexusCore = new NexusCore(PathLayout.nexusX(), PathLayout.nexusY());

        waveManager = new WaveManager(difficulty);
        economyManager = new EconomyManager();
        collisionManager = new CollisionManager();
        scoreDAO = new ScoreDAO();

        gameOver = false;
        scoreSaveAttempted = false;
    }

    // Memulai permainan
    public void startGame() {

        if (!gameOver && waveManager.getEnemiesToSpawn() == 0
                && waveManager.getEnemies().isEmpty()) {
            waveManager.startNextWave();
        }
    }

    // Memperbarui permainan
    public void update(double deltaTime, List<Tower> towers) {

        if (gameOver) {
            return;
        }

        // 1. Memperbarui wave
        waveManager.update(deltaTime);

        // 2. Memperbarui dan menjalankan serangan tower
        for (Tower tower : towers) {

            tower.update(deltaTime);

            if (!tower.canAttack()) {
                continue;
            }

            boolean hasTarget = false;
            for (Enemy enemy : waveManager.getEnemies()) {
                if (enemy != null && !enemy.isDead() && tower.isInRange(enemy)) {
                    hasTarget = true;
                    break;
                }
            }

            if (hasTarget) {
                // Polimorfisme: Rocket, Tesla, Ice, dan Pulse mengatur pola serangannya sendiri.
                tower.attackTargets(waveManager.getEnemies());
                tower.resetAttackCooldown();
            }
        }

        // 3. Memperbarui dan mengelola musuh
        Iterator<Enemy> iterator =
            waveManager.getEnemies().iterator();

        while (iterator.hasNext()) {

            Enemy enemy = iterator.next();

            // Musuh mati mendapatkan reward
            if (enemy.isDead()) {

                player.addCredits(enemy.getCreditReward());
                player.addScore(enemy.getScoreReward());

                iterator.remove();
                continue;
            }

            // Memperbarui pergerakan musuh
            enemy.update(deltaTime);

            // Memeriksa apakah musuh mencapai Nexus
            if (collisionManager.checkEnemyReachedNexus(
                    enemy,
                    nexusCore.getX(),
                    nexusCore.getY())) {

                nexusCore.takeDamage(50);

                iterator.remove();
            }
        }

        // 4. Memeriksa apakah Nexus hancur
        if (nexusCore.isDestroyed()) {

            gameOver = true;
            saveFinalScore();
            return;
        }

        // 5. Memeriksa apakah wave selesai
        if (waveManager.isWaveFinished()) {

            waveManager.startNextWave();

            System.out.println(
                "Memulai Wave " + waveManager.getCurrentWave()
            );
        }
    }

    // Menyimpan skor akhir ke database
    private void saveFinalScore() {

        if (scoreSaveAttempted || player == null) {
            return;
        }

        scoreSaveAttempted = true;

        try {

            boolean saved = scoreDAO.saveScore(
                player.getPlayerId(),
                player.getScore(),
                waveManager.getCurrentWave()
            );

            if (saved) {
                System.out.println(
                    "Skor akhir berhasil disimpan!"
                );
            } else {
                System.out.println(
                    "Skor akhir gagal disimpan!"
                );
            }

        } catch (SQLException e) {

            System.out.println(
                "Terjadi kesalahan saat menyimpan skor!"
            );

            e.printStackTrace();
        }
    }

    // Mengambil data player
    public Player getPlayer() {
        return player;
    }

    // Mengambil Nexus Core
    public NexusCore getNexusCore() {
        return nexusCore;
    }

    // Mengambil WaveManager
    public WaveManager getWaveManager() {
        return waveManager;
    }

    // Mengambil EconomyManager
    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    // Memeriksa status game
    public boolean isGameOver() {
        return gameOver;
    }

    public List<Enemy> getEnemiesSnapshot() {
        return new java.util.ArrayList<>(waveManager.getEnemies());
    }


    public void prepareResume(int completedWave) {
        waveManager.setCurrentWaveBeforeStart(Math.max(0, completedWave - 1));
    }

    public String getDifficulty() {
        return waveManager.getDifficulty();
    }

}
