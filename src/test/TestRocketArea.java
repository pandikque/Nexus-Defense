
package test;

import java.util.ArrayList;
import java.util.List;

import model.RocketLauncher;
import model.Enemy;
import model.ScoutDrone;

public class TestRocketArea {

    public static void main(String[] args) {

        // Membuat RocketLauncher
        RocketLauncher rocket = new RocketLauncher(0, 0);

        // Membuat beberapa musuh
        Enemy enemy1 = new ScoutDrone(90, 0, 100, 0, 500, 0);
        Enemy enemy2 = new ScoutDrone(130, 0, 100, 0, 500, 0);
        Enemy enemy3 = new ScoutDrone(145, 0, 100, 0, 500, 0);
        Enemy enemy4 = new ScoutDrone(161, 0, 100, 0, 500, 0);

        // Menyimpan musuh dalam List
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(enemy1);
        enemies.add(enemy2);
        enemies.add(enemy3);
        enemies.add(enemy4);

        System.out.println("=== TEST ROCKET LAUNCHER AoE ===");

        System.out.println("HP sebelum serangan:");
        System.out.println("Enemy 1: " + enemy1.getHp());
        System.out.println("Enemy 2: " + enemy2.getHp());
        System.out.println("Enemy 3: " + enemy3.getHp());
        System.out.println("Enemy 4: " + enemy4.getHp());

        // Menyerang menggunakan AoE
        rocket.attackArea(enemy1, enemies);

        System.out.println("\nHP setelah serangan:");
        System.out.println("Enemy 1: " + enemy1.getHp());
        System.out.println("Enemy 2: " + enemy2.getHp());
        System.out.println("Enemy 3: " + enemy3.getHp());
        System.out.println("Enemy 4: " + enemy4.getHp());
    }
}
