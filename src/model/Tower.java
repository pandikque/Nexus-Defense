
package model;

import interfaces.AttackListener;
import interfaces.Attackable;
import interfaces.Upgradable;
import java.util.List;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public abstract class Tower extends GameObject implements Attackable, Upgradable {

    private double damage;
    private double range;
    private int level;

    // Cooldown serangan
    private double attackCooldown;
    private double cooldownRemaining;

    // Listener visual (opsional). Hanya untuk efek tampilan, tidak memengaruhi gameplay.
    private AttackListener attackListener;

    public Tower(double x, double y, double damage, double range) {
        super(x, y);
        this.damage = damage;
        this.range = range;
        this.level = 1;

        this.attackCooldown = 1.0;
        this.cooldownRemaining = 0;
    }

    @Override
    public abstract void attack(Enemy target);

    // Perilaku serangan banyak target ditentukan oleh subclass.
    public void attackTargets(List<Enemy> enemies) {
        if (enemies == null) return;
        for (Enemy enemy : enemies) {
            if (enemy != null && !enemy.isDead() && isInRange(enemy)) {
                attack(enemy);
                return;
            }
        }
    }

    public abstract String getTowerType();

    // Mendaftarkan listener serangan untuk kebutuhan efek visual
    public void setAttackListener(AttackListener listener) {
        this.attackListener = listener;
    }

    // Memberi tahu listener bahwa tower baru saja menyerang target tertentu
    protected void notifyAttack(List<Enemy> targets) {
        if (attackListener != null && targets != null && !targets.isEmpty()) {
            attackListener.onTowerAttack(this, targets);
        }
    }

    // Mengatur cooldown tower
    public void setAttackCooldown(double cooldown) {
        if (cooldown > 0) {
            attackCooldown = cooldown;
        }
    }

    // Memeriksa apakah tower boleh menyerang
    public boolean canAttack() {
        return cooldownRemaining <= 0;
    }

    // Memulai cooldown setelah menyerang
    public void resetAttackCooldown() {
        cooldownRemaining = attackCooldown;
    }

    // Memperbarui cooldown
    @Override
    public void update(double deltaTime) {
        if (cooldownRemaining > 0) {
            cooldownRemaining -= deltaTime;

            if (cooldownRemaining < 0) {
                cooldownRemaining = 0;
            }
        }
    }

    // Memeriksa jarak musuh
    public boolean isInRange(Enemy target) {
        if (target == null) {
            return false;
        }

        double dx = target.getX() - getX();
        double dy = target.getY() - getY();

        double distance = Math.hypot(dx, dy);

        return distance <= range;
    }

    // Upgrade tower
    @Override
    public void upgrade() {
        level++;
        damage += 10;
    }

    public double getDamage() {
        return damage;
    }

    public double getRange() {
        return range;
    }

    public int getLevel() {
        return level;
    }
}
