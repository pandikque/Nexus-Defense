package model;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class PulseTurret extends Tower {

    // Constructor
    public PulseTurret(double x, double y) {
        super(x, y, 20, 150);
        setAttackCooldown(1.0);
    }

    //Serang musuh
    @Override 
    public void attack(Enemy target){
        if (target != null && !target.isDead() && isInRange(target)){
            target.takeDamage(getDamage());
            notifyAttack(java.util.Collections.singletonList(target));
        }
    }

    //pergerakan tower
    @Override 
    public void update(double deltaTime){
        super.update(deltaTime);
    }
    @Override
    public String getTowerType() { return "PulseTurret"; }

}
