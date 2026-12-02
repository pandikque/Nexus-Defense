package model;

public class Projectile extends GameObject {

    private  Enemy target;
    private  double speed;
    private double damage;
    private boolean hit;

    public Projectile(double x, double y, Enemy target, double speed, double damage) {
        super(x, y);
        this.target = target;
        this.speed = speed;
        this.damage = damage;
        this.hit = false;

        if (speed <= 0 || damage <= 0){
            throw new IllegalArgumentException(
                "Speed harus positif dan damage tidak boleh negatif."
            );
        }
    }

    @Override 
    public  void update(double deltaTime){
        if(hit || target == null || target.isDead()){
            hit = true;
            return;
        }

        double dx = target.getX() - getX();
        double dy = target.getY() - getY();

        double distance = Math.hypot(dx, dy);

        if (distance <= speed * deltaTime){
            target.takeDamage(damage);
            hit = true;
        }else if (distance > 0) {
            double moveDistance = speed * deltaTime;

            double moveX = (dx / distance) * moveDistance;
            double moveY = (dy / distance) * moveDistance;

            setPosition(getX() + moveX, getY() + moveY);
        }
    }

    public boolean isHit(){
        return  hit;
    }
}
