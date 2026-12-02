
package model;

import interfaces.Damageable;

public abstract class Enemy extends GameObject implements Damageable {

    // Atribut musuh
    private double hp;
    private double speed;
    private double slowMultiplier = 1.0;
    private double slowDuration = 0;

    // Constructor
    public Enemy(double x, double y, double hp, double speed) {
        super(x, y);
        this.hp = hp;
        this.speed = speed;
    }

    // Methode musuh terkena slow
    public void applySlow(double multiplier, double duration) {
        if (multiplier > 0 && multiplier < 1 && duration > 0) {
            slowMultiplier = multiplier;
            slowDuration = duration;
        }
    }

    // Mengatur pergerakan musuh
    public abstract void move(double deltaTime);

    // Memperbarui kondisi musuh
    @Override
    public void update(double deltaTime) {
        if (slowDuration > 0) {
            slowDuration -= deltaTime;

            if (slowDuration <= 0) {
                slowDuration = 0;
                slowMultiplier = 1.0;
            }
        }

        move(deltaTime);
    }

    // Implementasi method dari interface Damageable
    @Override
    public void takeDamage(double damage) {
        if (damage > 0) {
            hp -= damage;

            if (hp < 0) {
                hp = 0;
            }
        }
    }

    // Mengambil HP musuh
    public double getHp() {
        return hp;
    }

    // Mengambil speed musuh
    public double getSpeed() {
        return speed;
    }

    // Memeriksa apakah musuh sudah mati
    public boolean isDead() {
        return hp <= 0;
    }

    // Pergerakan musuh
    protected void moveTowards(double targetX, double targetY, double deltaTime) {
        double dx = targetX - getX();
        double dy = targetY - getY();

        double distance = Math.hypot(dx, dy);

        if (distance > 0) {
            double moveDistance = Math.min(
                getSpeed() * slowMultiplier * deltaTime,
                distance
            );

            double moveX = (dx / distance) * moveDistance;
            double moveY = (dy / distance) * moveDistance;

            setPosition(getX() + moveX, getY() + moveY);
        }
    }

    // Mengambil reward credit ketika musuh dikalahkan
    public abstract int getCreditReward();

    // Mengambil reward score ketika musuh dikalahkan
    public abstract int getScoreReward();
}
