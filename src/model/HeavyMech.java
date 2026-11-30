package model;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class HeavyMech extends Enemy {

    private double targetX;
    private double targetY;

    // Constructor
    public HeavyMech(double x, double y, double hp, double speed, double targetX, double targetY) {
        super(x, y, hp, speed);
        this.targetX = targetX;
        this.targetY = targetY;
    }

    // HeavyMech otw target
    @Override
    public void move(double deltaTime) {
        moveTowards(targetX, targetY, deltaTime);
    }
}
