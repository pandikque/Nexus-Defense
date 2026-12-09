
package model;

import interfaces.Damageable;

public abstract class Enemy extends GameObject implements Damageable {

    // Atribut musuh
    private double hp;
    private double speed;
    private double slowMultiplier = 1.0;
    private double slowDuration = 0;
    private final double maxHp;

    // Jalur waypoint yang diikuti musuh (null = lurus ke target)
    private double[][] route;
    private int routeIndex = 1;

    // Constructor
    public Enemy(double x, double y, double hp, double speed) {
        super(x, y);
        this.hp = hp;
        this.maxHp = hp;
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

    // HP maksimum musuh (dipakai untuk health bar)
    public double getMaxHp() {
        return maxHp;
    }

    // Apakah musuh sedang terkena efek slow (dipakai untuk efek visual es)
    public boolean isSlowed() {
        return slowDuration > 0;
    }

    // Mengambil speed musuh
    public double getSpeed() {
        return speed;
    }

    // Memeriksa apakah musuh sudah mati
    public boolean isDead() {
        return hp <= 0;
    }

    // Mengatur jalur waypoint yang harus diikuti musuh
    public void setRoute(double[][] route) {
        this.route = route;
        this.routeIndex = 1;
    }

    // Bergerak mengikuti jalur waypoint; jika tidak ada jalur, langsung ke target
    protected void followRoute(double targetX, double targetY, double deltaTime) {
        if (route == null || route.length == 0) {
            moveTowards(targetX, targetY, deltaTime);
            return;
        }

        // Jarak yang bisa ditempuh frame ini; sisa jarak diteruskan ke belokan berikutnya
        double remaining = getSpeed() * slowMultiplier * deltaTime;

        while (remaining > 0 && routeIndex < route.length) {
            double wx = route[routeIndex][0];
            double wy = route[routeIndex][1];
            double dist = Math.hypot(wx - getX(), wy - getY());

            if (dist <= remaining) {
                setPosition(wx, wy);
                remaining -= dist;
                routeIndex++;
            } else {
                setPosition(getX() + (wx - getX()) / dist * remaining,
                            getY() + (wy - getY()) / dist * remaining);
                remaining = 0;
            }
        }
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
