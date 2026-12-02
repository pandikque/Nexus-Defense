
package controller;

import java.util.ArrayList;
import java.util.List;

import model.Player;
import model.Tower;

import manager.EconomyManager;
import factory.TowerFactory;

public class TowerController {

    private Player player;
    private EconomyManager economyManager;
    private TowerFactory towerFactory;

    private List<Tower> towers;

    public TowerController(Player player) {

        this.player = player;

        economyManager = new EconomyManager();
        towerFactory = new TowerFactory();

        towers = new ArrayList<>();
    }

    // Membeli dan membuat tower
    
    public boolean buyTower(String towerType, double x, double y) {

        if (player == null) {
            return false;
        }

        // Buat tower terlebih dahulu
        Tower tower;

        try {
            tower = towerFactory.createTower(towerType, x, y);
        } catch (IllegalArgumentException e) {
            return false;
        }

        // Potong credit setelah tower berhasil dibuat
        boolean purchased = economyManager.purchaseTower(
            player, towerType
        );

        if (!purchased) {
            return false;
        }

        // Masukkan tower ke daftar
        towers.add(tower);

        return true;
    }


    // Mengambil daftar tower
    public List<Tower> getTowers() {
        return new ArrayList<>(towers);
    }
}
