package model;

import interfaces.Damageable;

//disusun dengan bantuan CGPT
public class NexusCore extends GameObject implements Damageable{

    private double hp;
    private double maxHp;

    //konstruksi
    public NexusCore(double x, double y){
        super(x, y);
        this.maxHp = 1000;
        this.hp = maxHp;
    }

    //nerima damage musuh
    @Override 
    public void takeDamage(double damage) {
        if (damage > 0) {
            hp -= damage;

            if(hp < 0){
                hp = 0;
            }
        }
    }

    //regen hp
    public void heal(double amount) {
        if(amount > 0){
            hp = Math.min(hp + amount, maxHp);
        }
    }

    //check core hancur
    public boolean isDestroyed(){
        return hp <= 0;
    }

    // ambil hp sekarang
    public double getHp(){
        return hp;
    }

    // ambil max HP
    public double getMaxHp() {
        return maxHp;
    }

    @Override 
    public  void update (double deltaTime){
        
    }
}
