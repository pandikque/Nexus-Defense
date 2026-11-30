package manager;

import  model.Player;

public class EconomyManager {

    //harga tower
    public int getTowerCost(String towerType) {
        switch (towerType) {
            case "PulseTurret":
                return  150;
                
            case "RocketLauncher":
                return 250;
            
            case "TeslaTower":
                return 300;

            case "IceTower":
                return 200;
        
            default:
                return -1;
        }
    }

    //proses pembelian tower
    public boolean purchaseTower(Player player, String towerType) {
        if (player == null){
            return false;
        }

        int cost = getTowerCost(towerType);

        if (cost <= 0){
            return  false;
        }
        return  player.spendCredits(cost);
    }
    //kasih reward credit ke player
    public void giveReward(Player player, int amount){
        if (player != null && amount > 0){
            player.addCredits(amount);
        }
    }
}
