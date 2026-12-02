
package factory;

import model.Tower;
import model.PulseTurret;
import model.RocketLauncher;
import model.TeslaTower;
import model.IceTower;

public class TowerFactory {

    public Tower createTower(String towerType, double x, double y) {

        switch (towerType) {

            case "PulseTurret":
                return new PulseTurret(x, y);

            case "RocketLauncher":
                return new RocketLauncher(x, y);

            case "TeslaTower":
                return new TeslaTower(x, y);

            case "IceTower":
                return new IceTower(x, y);

            default:
                throw new IllegalArgumentException(
                    "Jenis tower tidak dikenal: " + towerType
                );
        }
    }
}
