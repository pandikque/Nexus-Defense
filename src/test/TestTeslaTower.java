
package test;

import java.util.ArrayList;
import java.util.List;

import model.TeslaTower;
import model.Enemy;
import model.ScoutDrone;

public class TestTeslaTower {

    public static void main(String[] args) {

        // Membuat TeslaTower
        TeslaTower tesla = new TeslaTower(0, 0);

        // Membuat beberapa musuh
        Enemy enemy1 = new ScoutDrone(50, 0, 100, 0, 500, 0);
        Enemy enemy2 = new ScoutDrone(80, 0, 100, 0, 500, 0);
        Enemy enemy3 = new ScoutDrone(100, 0, 100, 0, 500, 0);
        Enemy enemy4 = new ScoutDrone(120, 0, 100, 0, 500, 0);
        Enemy enemy5 = new ScoutDrone(140, 0, 100, 0, 500, 0);

        // Menyimpan musuh dalam List
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(enemy1);
        enemies.add(enemy2);
        enemies.add(enemy3);
        enemies.add(enemy4);
        enemies.add(enemy5);

        System.out.println("=== TEST TESLA TOWER ===");

        System.out.println("HP sebelum serangan:");
        for (int i = 0; i < enemies.size(); i++) {
            System.out.println(
                "Enemy " + (i + 1) + ": " + enemies.get(i).getHp()
            );
        }

        // Melakukan serangan berantai
        tesla.attackChain(enemies);

        System.out.println("\nHP setelah serangan:");
        for (int i = 0; i < enemies.size(); i++) {
            System.out.println(
                "Enemy " + (i + 1) + ": " + enemies.get(i).getHp()
            );
        }
    }
}
