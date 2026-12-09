package model;

import java.util.List;

//Disusun dengan bantuan Chat GPT
public class TeslaTower extends Tower {

    private int maxTargets;

    public TeslaTower(double x, double y) {
        super(x, y, 15, 130);
        this.maxTargets = 3;
        setAttackCooldown(1.3);
    }

    //chain attack
    @Override 
    public void attack(Enemy target){
        if (target != null && !target.isDead() && isInRange(target)){
            target.takeDamage(getDamage());
        }
    }

    //Serang beberapa musuh sekaligus
    public void attackChain(List<Enemy> enemies){
        int targetsHit = 0;
        List<Enemy> hitTargets = new java.util.ArrayList<>();

        for (Enemy enemy : enemies) {
            if (enemy != null && !enemy.isDead() && isInRange(enemy)){
                enemy.takeDamage(getDamage());
                targetsHit++;
                hitTargets.add(enemy);

                if (targetsHit >= maxTargets){
                    break;
                }
            }
        }

        notifyAttack(hitTargets);
    }

    @Override
    public void update(double deltaTime){
        super.update(deltaTime);
    }

    public int getMaxTargets() {
        return maxTargets;
    }
    @Override
    public String getTowerType() { return "TeslaTower"; }


    @Override
    public void attackTargets(List<Enemy> enemies) {
        attackChain(enemies);
    }

}
