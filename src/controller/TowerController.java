
package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import model.Player;
import model.Tower;

import manager.EconomyManager;
import factory.TowerFactory;
import exception.InsufficientCreditsException;
import exception.InvalidPlayerException;

public class TowerController {

    private Player player;
    private EconomyManager economyManager;
    private TowerFactory towerFactory;

    private List<Tower> towers;
    private interfaces.AttackListener attackListener;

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

        // Hubungkan listener efek visual (jika sudah terpasang)
        tower.setAttackListener(attackListener);

        // Masukkan tower ke daftar
        towers.add(tower);

        return true;
    }


    // Mendaftarkan listener serangan (efek visual) untuk semua tower,
    // termasuk tower yang sudah ada maupun yang dibeli kemudian.
    public void setAttackListener(interfaces.AttackListener listener) {
        this.attackListener = listener;
        for (Tower tower : towers) {
            tower.setAttackListener(listener);
        }
    }

    // Mengambil daftar tower
    public List<Tower> getTowers() {
        return new ArrayList<>(towers);
    }

    public void buyTowerOrThrow(String towerType, double x, double y)
            throws InvalidPlayerException, InsufficientCreditsException {
        if (player == null) {
            throw new InvalidPlayerException("Profil pemain tidak tersedia.");
        }
        int cost = economyManager.getTowerCost(towerType);
        if (cost <= 0) {
            throw new InvalidPlayerException("Jenis tower tidak dikenal.");
        }
        if (player.getCredits() < cost) {
            throw new InsufficientCreditsException("Kredit tidak cukup untuk membeli tower ini.");
        }
        if (!buyTower(towerType, x, y)) {
            throw new InvalidPlayerException("Tower gagal dipasang.");
        }
    }


    public Map<String, Integer> getTowerCounts() {
        Map<String, Integer> counts = new HashMap<>();
        for (Tower tower : towers) {
            counts.merge(tower.getTowerType(), 1, Integer::sum);
        }
        return counts;
    }

}
