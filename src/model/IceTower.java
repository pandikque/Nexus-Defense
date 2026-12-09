package model;

//disusun dengan bantuan CGPT
public class IceTower extends Tower {

    private double slowMultiplier;
    private double slowDuration;

    public IceTower(double x, double y) {
        super(x, y, 10, 120);
        this.slowMultiplier = 0.5;
        this.slowDuration = 3.0;
        setAttackCooldown(1.0);
    }

    //nyerang musung dan ngasih efek slow
    @Override 
    public void attack(Enemy target){
        if (target != null && !target.isDead() && isInRange(target)){
            target.takeDamage(getDamage());
            target.applySlow(slowMultiplier, slowDuration);
            notifyAttack(java.util.Collections.singletonList(target));
        }
    }

    @Override 
    public void update(double deltaTime){
        super.update(deltaTime);
    }

    public  double getSlowMultiplier(){
        return slowMultiplier;
    }

    public double getSlowDuration() {
        return  slowDuration;
    }
    @Override
    public String getTowerType() { return "IceTower"; }

}
