package interfaces;

import java.util.List;

import model.Enemy;
import model.Tower;

// Listener opsional agar lapisan visual (view) tahu kapan tower menyerang.
// Hanya untuk efek tampilan; tidak mengubah damage maupun cooldown.
public interface AttackListener {

    // targets[0] adalah target utama. Pada TeslaTower berisi urutan chain,
    // pada RocketLauncher targets[0] adalah titik ledakan.
    void onTowerAttack(Tower tower, List<Enemy> targets);
}
