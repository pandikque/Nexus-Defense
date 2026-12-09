package factory;

import model.Enemy;
import model.AssaultBot;
import model.ScoutDrone;
import model.HeavyMech;
import model.PathLayout;

public class EnemyFactory {

    public Enemy createEnemy(String enemyType, double x, double y, double targetX, double targetY) {
        Enemy enemy = buildEnemy(enemyType, x, y, targetX, targetY);
        // Musuh mengikuti jalur ular dari PathLayout
        enemy.setRoute(PathLayout.WAYPOINTS);
        return enemy;
    }

    private Enemy buildEnemy(String enemyType, double x, double y, double targetX, double targetY) {
        switch (enemyType) {
            case "ScoutDrone":
                return new ScoutDrone(x, y, 50, 100, targetX, targetY);
                
            case "AssaultBot":
                return new AssaultBot(x, y, 100, 60, targetX, targetY);
                
            case "HeavyMech":
                return new HeavyMech(x, y, 250, 30, targetX, targetY);
                
            default:
                throw new IllegalArgumentException("Jenis musuh tidak dikenal: " + enemyType);
            
        }
    }
}
