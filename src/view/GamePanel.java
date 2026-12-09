package view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import controller.GameController;
import model.Tower;
import model.Enemy;

public class GamePanel extends JPanel {
    private final GameController controller;
    private final java.util.function.BiConsumer<Double, Double> placementHandler;

    public GamePanel(GameController controller,
                     java.util.function.BiConsumer<Double, Double> placementHandler) {
        this.controller = controller;
        this.placementHandler = placementHandler;
        setPreferredSize(new Dimension(900, 520));
        setBackground(new Color(10, 18, 32));
        setFocusable(true);
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                double sx = 900.0 / Math.max(1, getWidth());
                double sy = 520.0 / Math.max(1, getHeight());
                
                GamePanel.this.placementHandler.accept(e.getX() * sx, e.getY() * sy);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.scale(getWidth() / 900.0, getHeight() / 520.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Grid arena
        g.setColor(new Color(21, 34, 52));
        for (int x = 0; x <= 900; x += 40) g.drawLine(x, 0, x, 520);
        for (int y = 0; y <= 520; y += 40) g.drawLine(0, y, 900, y);

        // Jalur musuh
        g.setStroke(new BasicStroke(38, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(47, 62, 78));
        g.drawLine(0, 100, 500, 100);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(102, 128, 150));
        g.drawLine(0, 100, 500, 100);

        // Garis dekoratif arena
        g.setColor(new Color(48, 75, 94));
        g.drawRoundRect(12, 12, 876, 496, 18, 18);

        // Nexus
        double nexusX = controller.getGameManager().getNexusCore().getX();
        double nexusY = controller.getGameManager().getNexusCore().getY();
        g.setColor(new Color(20, 190, 210, 45));
        g.fillOval((int)nexusX - 36, (int)nexusY - 36, 72, 72);
        g.setColor(new Color(65, 225, 235));
        g.setStroke(new BasicStroke(3));
        g.drawOval((int)nexusX - 25, (int)nexusY - 25, 50, 50);
        g.setColor(new Color(190, 255, 255));
        g.fillOval((int)nexusX - 10, (int)nexusY - 10, 20, 20);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.drawString("NEXUS", (int)nexusX - 21, (int)nexusY + 43);

        // Tower dan jangkauan
        List<Tower> towers = controller.getTowerController().getTowers();
        for (Tower tower : towers) {
            int x = (int)tower.getX(), y = (int)tower.getY();
            g.setColor(new Color(70, 160, 255, 24));
            g.fillOval(x - (int)tower.getRange(), y - (int)tower.getRange(),
                    (int)(tower.getRange() * 2), (int)(tower.getRange() * 2));
            g.setColor(new Color(90, 175, 245, 80));
            g.drawOval(x - (int)tower.getRange(), y - (int)tower.getRange(),
                    (int)(tower.getRange() * 2), (int)(tower.getRange() * 2));
            Color towerColor;
            switch (tower.getTowerType()) {
                case "RocketLauncher": towerColor = new Color(255, 145, 70); break;
                case "TeslaTower": towerColor = new Color(180, 120, 255); break;
                case "IceTower": towerColor = new Color(90, 220, 245); break;
                default: towerColor = new Color(100, 220, 150);
            }
            g.setColor(towerColor);
            g.fillRoundRect(x - 13, y - 13, 26, 26, 7, 7);
            g.setColor(Color.WHITE);
            g.drawRoundRect(x - 13, y - 13, 26, 26, 7, 7);
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString(tower.getTowerType().replace("Launcher", "")
                    .replace("Turret", ""), x - 25, y + 25);
        }

        // Musuh
        for (Enemy enemy : controller.getEnemiesSnapshot()) {
            if (enemy == null || enemy.isDead()) continue;
            int x = (int)enemy.getX(), y = (int)enemy.getY();
            Color enemyColor = enemy.getHp() > 180 ? new Color(235, 90, 95)
                    : enemy.getHp() > 70 ? new Color(245, 170, 70)
                    : new Color(255, 220, 100);
            g.setColor(enemyColor);
            g.fillOval(x - 10, y - 10, 20, 20);
            g.setColor(new Color(35, 15, 20));
            g.drawOval(x - 10, y - 10, 20, 20);
            g.setColor(new Color(235, 70, 80));
            g.fillRoundRect(x - 13, y - 17, 26, 4, 3, 3);
            g.setColor(new Color(100, 235, 130));
            int hpWidth = (int)Math.max(0, Math.min(26, 26 * enemy.getHp() / 250.0));
            g.fillRoundRect(x - 13, y - 17, hpWidth, 4, 3, 3);
        }

        g.setColor(new Color(205, 220, 235));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("Klik arena untuk memasang tower pada posisi yang dipilih.", 22, 486);
        g.dispose();
    }
}
