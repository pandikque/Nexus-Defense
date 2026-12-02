
package manager;

import model.Enemy;
import model.Projectile;

public class CollisionManager {

    // Memeriksa tabrakan projectile dengan musuh
    public boolean checkProjectileCollision(
            Projectile projectile, Enemy enemy) {

        if (projectile == null || enemy == null) {
            return false;
        }

        if (projectile.isHit() || enemy.isDead()) {
            return false;
        }

        double dx = projectile.getX() - enemy.getX();
        double dy = projectile.getY() - enemy.getY();

        double distance = Math.hypot(dx, dy);

        return distance <= 15;
    }

    // Memeriksa apakah musuh mencapai Nexus
    public boolean checkEnemyReachedNexus(
            Enemy enemy, double nexusX, double nexusY) {

        if (enemy == null || enemy.isDead()) {
            return false;
        }

        double dx = enemy.getX() - nexusX;
        double dy = enemy.getY() - nexusY;

        double distance = Math.hypot(dx, dy);

        return distance <= 20;
    }
}
