
package manager;

import java.util.List;
import java.util.Iterator;
import java.sql.SQLException;

import model.Tower;
import model.RocketLauncher;
import model.TeslaTower;

import dao.ScoreDAO;
import model.Player;
import model.NexusCore;
import model.Enemy;

public class GameManager {

    private Player player;
    private NexusCore nexusCore;

    private WaveManager waveManager;
    private EconomyManager economyManager;
    private CollisionManager collisionManager;
    private ScoreDAO scoreDAO;

    private boolean gameOver;
    private boolean scoreSaveAttempted;

    public GameManager(Player player) {

        if (player == null) {
            throw new IllegalArgumentException(
                "Player tidak boleh null"
            );
        }

        this.player = player;

        nexusCore = new NexusCore(500, 100);

        waveManager = new WaveManager();
        economyManager = new EconomyManager();
        collisionManager = new CollisionManager();
        scoreDAO = new ScoreDAO();

        gameOver = false;
        scoreSaveAttempted = false;
    }

    // Memulai permainan
    public void startGame() {
        if (!gameOver && waveManager.getCurrentWave() == 0) {
            waveManager.startNextWave();
        }
    }

    // Memperbarui permainan
public void update(double deltaTime, List<Tower> towers) {

    if (gameOver) {
        return;
    }

    // Memperbarui wave
    waveManager.update(deltaTime);

    // Memperbarui dan menjalankan serangan tower
    for (Tower tower : towers) {

        tower.update(deltaTime);

        if (!tower.canAttack()) {
            continue;
        }

        Enemy target = null;

        // Mencari musuh yang berada dalam jangkauan tower
        for (Enemy enemy : waveManager.getEnemies()) {

            if (enemy != null && !enemy.isDead()
                    && tower.isInRange(enemy)) {

                target = enemy;
                break;
            }
        }

        // Menyerang musuh
        if (target != null) {

            if (tower instanceof RocketLauncher) {

                ((RocketLauncher) tower).attackArea(
                    target, waveManager.getEnemies()
                );

            } else if (tower instanceof TeslaTower) {

                ((TeslaTower) tower).attackChain(
                    waveManager.getEnemies()
                );

            } else {

                tower.attack(target);
            }

            tower.resetAttackCooldown();

            // Memberikan hadiah untuk musuh yang berhasil dikalahkan
            Iterator<Enemy> rewardIterator =
                waveManager.getEnemies().iterator();

            while (rewardIterator.hasNext()) {

                Enemy enemy = rewardIterator.next();

                if (enemy.isDead()) {

                    player.addCredits(enemy.getCreditReward());
                    player.addScore(enemy.getScoreReward());

                    rewardIterator.remove();
                }
            }
        }
    }

    // Memperbarui pergerakan musuh
    Iterator<Enemy> iterator =
        waveManager.getEnemies().iterator();

    while (iterator.hasNext()) {

        Enemy enemy = iterator.next();

        enemy.update(deltaTime);

        // Periksa apakah musuh mencapai Nexus
        if (collisionManager.checkEnemyReachedNexus(
                enemy, nexusCore.getX(), nexusCore.getY())) {

            nexusCore.takeDamage(50);
            enemy.takeDamage(enemy.getHp());
        }

        // Hapus musuh yang sudah mati
        if (enemy.isDead()) {
            iterator.remove();
        }
    }

    // Periksa apakah Nexus hancur
    if (nexusCore.isDestroyed()) {

        gameOver = true;
        saveFinalScore();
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
                System.out.println("Skor akhir berhasil disimpan!");
            } else {
                System.out.println("Skor akhir gagal disimpan!");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan saat menyimpan skor!");
            e.printStackTrace();
        }
    }

    // Mengambil data player
    public Player getPlayer() {
        return player;
    }

    public NexusCore getNexusCore() {
        return nexusCore;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
