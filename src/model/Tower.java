package model;

import interfaces.Attackable;
import interfaces.Upgradable;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public abstract class Tower extends GameObject implements Attackable, Upgradable {

    //Atribut tower
    private double damage;
    private double range;
    private int level;

    // konstruksi
    public Tower(double x, double y, double damage, double range){
        super(x, y);
        this.damage = damage;
        this.range = range;
        this.level = 1;
    }

    
        //serang musuh
        @Override 
        public abstract void attack(Enemy target);

        //chek posisi musuh
        public boolean isInRange(Enemy target) {
            double dx = target.getX() - getX();
            double dy = target.getY() - getY();

            double distance = Math.hypot(dx, dy);

            return distance <= range;
        }

        //upgrade
        @Override 
        public void upgrade() {
            level++;
            damage += 10;
        }

        //ambil damage
        public double getDamage(){
            return damage;
        }

        // range tower
        public double getRange(){
            return range;
        }

        //level tower
        public int getLevel(){
            return  level;
        }
}
