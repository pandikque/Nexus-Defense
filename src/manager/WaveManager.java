
package manager;

import java.util.ArrayList;
import java.util.List;

import model.Enemy;
import model.PathLayout;
import factory.EnemyFactory;

public class WaveManager {

    private int currentWave;
    private int enemiesToSpawn;
    private double spawnTimer;
    private double spawnInterval;

    private List<Enemy> enemies;
    private EnemyFactory enemyFactory;
    private String difficulty;

    public WaveManager() {
        this("Normal");
    }

    public WaveManager(String difficulty) {
        currentWave = 0;
        enemiesToSpawn = 0;
        spawnTimer = 0;
        spawnInterval = 2.0;

        enemies = new ArrayList<>();
        enemyFactory = new EnemyFactory();
        this.difficulty = ("Easy".equals(difficulty) || "Hard".equals(difficulty))
                ? difficulty : "Normal";
    }

    // Memulai wave baru
    public void startNextWave() {

        if (currentWave > 0 && !isWaveFinished()) {
        return;
    }

        currentWave++;

        if ("Easy".equals(difficulty)) {
            enemiesToSpawn = 4 + currentWave;
            spawnInterval = 2.5;
        } else if ("Hard".equals(difficulty)) {
            enemiesToSpawn = 7 + (currentWave * 3);
            spawnInterval = 1.5;
        } else {
            enemiesToSpawn = 5 + (currentWave * 2);
            spawnInterval = 2.0;
        }
        spawnTimer = 0;
    }

    // Memperbarui proses spawn musuh
    public void update(double deltaTime) {

        if (enemiesToSpawn <= 0) {
            return;
        }

        spawnTimer += deltaTime;

        if (spawnTimer >= spawnInterval) {
            spawnEnemy();
            spawnTimer = 0;
        }
    }

    // Membuat musuh berdasarkan wave
    private void spawnEnemy() {

        String enemyType;

        if (currentWave == 1) {
            enemyType = "ScoutDrone";

        } else if (currentWave <= 3) {
            enemyType = "AssaultBot";

        } else {
            enemyType = "HeavyMech";
        }

        Enemy enemy = enemyFactory.createEnemy(
            enemyType,
            PathLayout.spawnX(), PathLayout.spawnY(),
            PathLayout.nexusX(), PathLayout.nexusY()
        );

        enemies.add(enemy);
        enemiesToSpawn--;
    }

    // Mengambil daftar musuh
    public List<Enemy> getEnemies() {
        return enemies;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public boolean isWaveFinished() {
        return enemiesToSpawn == 0 && enemies.isEmpty();
    }

    // Mengambil jumlah musuh yang belum di-spawn
    public int getEnemiesToSpawn() {
        return enemiesToSpawn;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setCurrentWaveBeforeStart(int completedWave) {
        if (currentWave == 0 && completedWave >= 0) {
            currentWave = completedWave;
        }
    }

}
