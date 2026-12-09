package model;

import java.util.List;

//Disusun dengan bantuan Chat GPT
public class RocketLauncher extends Tower {

    private double splashRadius;

    public RocketLauncher(double x, double y) {
        super(x, y, 40, 100);
        this.splashRadius = 60;
        setAttackCooldown(1.5);
    }

    //Serang musuh ke 1 target
    @Override 
    public void attack(Enemy target) {
        if (target != null && !target.isDead() && isInRange(target)) {
            target.takeDamage(getDamage());
        }
    }

    //splash damage
    public void attackArea(Enemy target, List<Enemy> enemies) {
        if (target == null || target.isDead() || !isInRange(target)){
            return;
        }

        double impactX = target.getX();
        double impactY = target.getY();
        List<Enemy> hitEnemies = new java.util.ArrayList<>();
        hitEnemies.add(target); // target utama selalu pertama (titik ledakan)

        for (Enemy enemy : enemies){
            if (enemy !=null && !enemy.isDead()){
                double dx = enemy.getX() - impactX;
                double dy = enemy.getY() - impactY;

                double distance = Math.hypot(dx, dy);

                if(distance <= splashRadius) {
                    enemy.takeDamage(getDamage());
                    if (enemy != target) {
                        hitEnemies.add(enemy);
                    }
                }
            }
        }

        notifyAttack(hitEnemies);
    }

    @Override 
    public void update(double deltaTime){
        super.update(deltaTime);
    }

    public  double getSplashRadius(){
        return splashRadius;
    }
    @Override
    public String getTowerType() { return "RocketLauncher"; }


    @Override
    public void attackTargets(List<Enemy> enemies) {
        if (enemies == null) return;
        Enemy target = null;
        for (Enemy enemy : enemies) {
            if (enemy != null && !enemy.isDead() && isInRange(enemy)) {
                target = enemy;
                break;
            }
        }
        if (target != null) attackArea(target, enemies);
    }

}
