
package test;

import model.IceTower;
import model.Enemy;
import model.ScoutDrone;

public class TestIceTower {

    public static void main(String[] args) {

        // Membuat IceTower
        IceTower iceTower = new IceTower(0, 0);

        // Membuat musuh
        Enemy enemy = new ScoutDrone(
            50, 0, 100, 100, 500, 0
        );

        System.out.println("=== TEST ICE TOWER ===");

        System.out.println("HP sebelum serangan: " + enemy.getHp());
        System.out.println("Speed sebelum serangan: " + enemy.getSpeed());

        // Menyerang musuh
        iceTower.attack(enemy);

        System.out.println("\n=== SETELAH SERANGAN ===");
        System.out.println("HP musuh: " + enemy.getHp());

        // Menguji pergerakan saat terkena slow
        double posisiAwal = enemy.getX();

        enemy.update(1.0);

        double posisiSaatSlow = enemy.getX();

        System.out.println(
            "Jarak gerak saat slow: "
            + (posisiSaatSlow - posisiAwal)
        );

        // Menunggu efek slow habis
        enemy.update(3.0);

        double posisiSebelumNormal = enemy.getX();

        // Menguji pergerakan setelah slow habis
        enemy.update(1.0);

        double posisiSetelahNormal = enemy.getX();

        System.out.println("\n=== SETELAH SLOW HABIS ===");
        System.out.println(
            "Jarak gerak setelah slow: "
            + (posisiSetelahNormal - posisiSebelumNormal)
        );
    }
}
