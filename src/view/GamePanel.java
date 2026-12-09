package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import controller.GameController;
import model.Enemy;
import model.NexusCore;
import model.PathLayout;
import model.Tower;

/**
 * Panel arena. Seluruh gameplay tetap dihitung oleh GameController/GameManager;
 * panel ini hanya menggambar dan menganimasikan tampilannya.
 *
 * Animasi digerakkan oleh game loop: GameFrame memanggil advanceAnimation(delta)
 * setelah gameController.update(delta), lalu repaint() seperti sebelumnya.
 * Saat game di-pause, animasi ikut berhenti.
 */
public class GamePanel extends JPanel {

    private static final int W = 900;
    private static final int H = 520;

    private final GameController controller;
    private final java.util.function.BiConsumer<Double, Double> placementHandler;

    private final EffectManager effects = new EffectManager();

    // ---- state animasi (ditulis game loop, dibaca Event Dispatch Thread) ----
    private volatile double animTime = 0;
    private volatile List<Enemy> enemyFrame = null;
    private volatile double nexusHit = 0;
    private double lastNexusHp = -1;

    private final Map<Enemy, EnemyVisual> visuals = new ConcurrentHashMap<>();
    private final List<EnemyVisual> dying = new CopyOnWriteArrayList<>();

    private BufferedImage background;
    private final Map<String, BufferedImage> rangeCache = new java.util.HashMap<>();

    // State visual per musuh (tidak memengaruhi gameplay)
    private static class EnemyVisual {
        final Enemy enemy;
        final String type;
        volatile double phase;
        volatile double flash;
        volatile double lastHp;
        volatile double x, y;
        volatile double deathTimer;

        EnemyVisual(Enemy e) {
            enemy = e;
            type = e.getClass().getSimpleName();
            phase = (System.identityHashCode(e) % 100) / 10.0;
            lastHp = e.getHp();
            x = e.getX();
            y = e.getY();
        }
    }

    private static class DrawItem {
        final double y;
        final Runnable action;
        DrawItem(double y, Runnable action) {
            this.y = y;
            this.action = action;
        }
    }

    public GamePanel(GameController controller,
                     java.util.function.BiConsumer<Double, Double> placementHandler) {
        this.controller = controller;
        this.placementHandler = placementHandler;

        // Efek serangan: semua tower (yang sudah ada maupun baru) melapor ke EffectManager
        controller.getTowerController().setAttackListener(effects);

        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(8, 15, 27));
        setFocusable(true);

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                double sx = 900.0 / Math.max(1, getWidth());
                double sy = 520.0 / Math.max(1, getHeight());
                GamePanel.this.placementHandler.accept(
                        e.getX() * sx, e.getY() * sy);
            }
        });
    }

    // ================= ANIMASI (dipanggil dari game loop) =================

    public void advanceAnimation(double dt) {
        if (dt <= 0) return;
        animTime += dt;

        List<Tower> towers = controller.getTowerController().getTowers();
        List<Enemy> enemies = controller.getEnemiesSnapshot();
        enemyFrame = enemies;

        // Kepala tower bidik berputar mengikuti musuh pertama dalam jangkauan
        for (Tower t : towers) {
            String type = t.getTowerType();
            if (!"PulseTurret".equals(type) && !"RocketLauncher".equals(type)) continue;
            for (Enemy e : enemies) {
                if (e != null && !e.isDead() && t.isInRange(e)) {
                    double want = Math.atan2(e.getY() - t.getY(), e.getX() - t.getX());
                    double cur = effects.getAim(t);
                    double step = 7.0 * dt;
                    cur += Gfx.clamp(Gfx.normalizeAngle(want - cur), -step, step);
                    effects.setAim(t, cur);
                    break;
                }
            }
        }

        // Status visual musuh (fase jalan, kilatan saat terkena damage)
        Set<Enemy> present = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Enemy e : enemies) {
            if (e == null) continue;
            present.add(e);
            EnemyVisual v = visuals.get(e);
            if (v == null) {
                v = new EnemyVisual(e);
                visuals.put(e, v);
            }
            double rate = 3.0 + e.getSpeed() * 0.06;
            v.phase += dt * rate * (e.isSlowed() ? 0.5 : 1.0);
            if (e.getHp() < v.lastHp - 0.01) {
                v.flash = 1.0;
            }
            v.lastHp = e.getHp();
            v.flash = Math.max(0, v.flash - dt * 6);
            v.x = e.getX();
            v.y = e.getY();
        }

        // Musuh yang hilang dari daftar: mati (ledakan) atau menabrak Nexus
        Iterator<Map.Entry<Enemy, EnemyVisual>> it = visuals.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Enemy, EnemyVisual> en = it.next();
            if (present.contains(en.getKey())) continue;
            EnemyVisual v = en.getValue();
            if (en.getKey().isDead()) {
                v.flash = 1.0;
                v.deathTimer = 0.14; // tunda sebentar agar peluru sempat tiba
                dying.add(v);
            } else {
                effects.spawnNexusHit(v.x, v.y);
            }
            it.remove();
        }
        for (EnemyVisual v : dying) {
            v.deathTimer -= dt;
            if (v.deathTimer <= 0) {
                effects.spawnDeath(v.x, v.y, v.type);
                dying.remove(v);
            }
        }

        // Nexus berkedip saat HP berkurang
        double hp = controller.getGameManager().getNexusCore().getHp();
        if (lastNexusHp >= 0 && hp < lastNexusHp - 0.01) {
            nexusHit = 1.0;
        }
        lastNexusHp = hp;
        nexusHit = Math.max(0, nexusHit - dt * 2.5);

        effects.update(dt);
    }

    // ================= PAINT =================

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.scale(getWidth() / (double) W, getHeight() / (double) H);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        final double t = animTime;

        g.drawImage(getBackground900(), 0, 0, null);
        drawAnimatedPath(g, t);

        NexusCore nexus = controller.getGameManager().getNexusCore();
        List<Tower> towers = controller.getTowerController().getTowers();
        List<Enemy> enemies = enemyFrame;
        if (enemies == null) {
            enemies = controller.getEnemiesSnapshot();
        }

        // Lingkaran jangkauan di bawah semua sprite
        for (Tower tower : towers) {
            drawRange(g, tower);
        }

        SpriteRenderer.drawNexus(g, nexus.getX(), nexus.getY(), t,
                nexus.getHp() / Math.max(1, nexus.getMaxHp()), nexusHit);

        // Tower dan musuh diurutkan menurut y agar tumpang tindih terlihat wajar
        List<DrawItem> items = new ArrayList<>();
        for (final Tower tower : towers) {
            items.add(new DrawItem(tower.getY() + 12, () ->
                    SpriteRenderer.drawTower(g, tower, t,
                            effects.getAim(tower), effects.getPulse(tower))));
        }
        for (final Enemy enemy : enemies) {
            if (enemy == null || enemy.isDead()) continue;
            final EnemyVisual v = visuals.get(enemy);
            final double phase = v == null ? 0 : v.phase;
            final double flash = v == null ? 0 : v.flash;
            items.add(new DrawItem(enemy.getY() + 14, () ->
                    SpriteRenderer.drawEnemy(g, enemy, phase, flash, t)));
        }
        for (final EnemyVisual v : dying) {
            items.add(new DrawItem(v.y + 14, () ->
                    SpriteRenderer.drawEnemy(g, v.enemy, v.phase, 1.0, t)));
        }
        items.sort(Comparator.comparingDouble(d -> d.y));
        for (DrawItem item : items) {
            item.action.run();
        }

        // Efek serangan di atas sprite
        effects.render(g);

        // Health bar musuh paling atas
        for (Enemy enemy : enemies) {
            if (enemy == null || enemy.isDead()) continue;
            SpriteRenderer.drawEnemyBar(g, enemy);
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(new Color(150, 210, 230));
        g.drawString("NEXUS DEFENSE // TACTICAL ARENA", 22, 30);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(190, 215, 230));
        g.drawString("Klik arena untuk memasang tower.", 22, 490);

        g.dispose();
    }

    // Lingkaran jangkauan digambar sekali ke gambar cache per jenis+radius
    // (menggambar oval besar dengan garis putus-putus tiap frame cukup mahal).
    private void drawRange(Graphics2D g, Tower tower) {
        String type = tower.getTowerType();
        int range = (int) tower.getRange();
        String key = type + ":" + range;

        BufferedImage img = rangeCache.get(key);
        if (img == null) {
            Color color = SpriteRenderer.towerColor(type);
            int size = range * 2 + 4;
            img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D rg = img.createGraphics();
            rg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            rg.setColor(Gfx.alpha(color, 0.07));
            rg.fillOval(2, 2, range * 2, range * 2);
            rg.setColor(Gfx.alpha(color, 0.30));
            rg.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 5f}, 0f));
            rg.drawOval(2, 2, range * 2, range * 2);
            rg.dispose();
            rangeCache.put(key, img);
        }
        g.drawImage(img, (int) tower.getX() - range - 2, (int) tower.getY() - range - 2, null);
    }

    // ================= BACKGROUND =================

    // Bagian statis (gradient, grid, jalur) digambar sekali ke gambar cache
    private BufferedImage getBackground900() {
        if (background == null) {
            BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            drawStaticBackground(g);
            g.dispose();
            background = img;
        }
        return background;
    }

    private void drawStaticBackground(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(8, 18, 34),
                W, H, new Color(17, 35, 52)));
        g.fillRect(0, 0, W, H);

        // Grid
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(35, 75, 95, 55));
        for (int x = 0; x <= W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y <= H; y += 40) g.drawLine(0, y, W, y);

        // Titik persimpangan grid
        g.setColor(new Color(60, 150, 175, 70));
        for (int x = 40; x < W; x += 40) {
            for (int y = 40; y < H; y += 40) {
                g.fillRect(x - 1, y - 1, 3, 3);
            }
        }

        // Vignette
        Gfx.radial(g, W / 2.0, H / 2.0, 560,
                new float[]{0f, 0.65f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)});

        // Jalur musuh (lane panel logam dengan garis neon), berbentuk ular
        Path2D.Double lane = buildLanePath();
        g.setStroke(new BasicStroke(62, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(40, 200, 230, 20));
        g.draw(lane);
        g.setStroke(new BasicStroke(48, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(16, 25, 36));
        g.draw(lane);
        g.setStroke(new BasicStroke(42, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(34, 50, 66));
        g.draw(lane);

        // sambungan panel (tegak lurus arah jalur, tiap 50 satuan)
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(12, 20, 30, 170));
        double half = PathLayout.LANE_WIDTH / 2;
        for (double d = 25; d < pathLength(); d += 50) {
            double[] p = pointAt(d);
            g.draw(new Line2D.Double(p[0] - p[3] * half, p[1] + p[2] * half,
                                     p[0] + p[3] * half, p[1] - p[2] * half));
        }

        // garis tepi neon (kontur kiri dan kanan jalur)
        Shape edges = new BasicStroke((float) PathLayout.LANE_WIDTH,
                BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND).createStrokedShape(lane);
        g.setStroke(new BasicStroke(6));
        g.setColor(new Color(40, 210, 240, 30));
        g.draw(edges);
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(70, 190, 220, 190));
        g.draw(edges);

        // lampu dekoratif
        g.setColor(new Color(35, 210, 235, 100));
        for (int x = 390; x < W; x += 120) {
            g.fillOval(x, 478, 3, 3);
        }

        // bingkai + siku sudut
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(50, 125, 155));
        g.drawRoundRect(12, 12, 876, 496, 18, 18);
        g.setStroke(new BasicStroke(2.5f));
        g.setColor(new Color(70, 220, 245, 200));
        int[][] corners = {{12, 12, 1, 1}, {888, 12, -1, 1}, {12, 508, 1, -1}, {888, 508, -1, -1}};
        for (int[] c : corners) {
            g.drawLine(c[0], c[1] + c[3] * 20, c[0], c[1]);
            g.drawLine(c[0], c[1], c[0] + c[2] * 20, c[1]);
        }
    }

    // ================= GEOMETRI JALUR =================

    // Path2D garis tengah jalur dengan belokan membulat (sama dengan waypoint musuh)
    private Path2D.Double buildLanePath() {
        double[][] c = PathLayout.CORNERS;
        Path2D.Double path = new Path2D.Double();
        path.moveTo(c[0][0], c[0][1]);
        for (int i = 1; i < c.length - 1; i++) {
            double[] in = PathLayout.cornerEntry(c[i - 1], c[i]);
            double[] out = PathLayout.cornerExit(c[i], c[i + 1]);
            path.lineTo(in[0], in[1]);
            path.quadTo(c[i][0], c[i][1], out[0], out[1]);
        }
        path.lineTo(c[c.length - 1][0], c[c.length - 1][1]);
        return path;
    }

    // Panjang total jalur sepanjang waypoint
    private double pathLength() {
        double[][] w = PathLayout.WAYPOINTS;
        double total = 0;
        for (int i = 1; i < w.length; i++) {
            total += Math.hypot(w[i][0] - w[i - 1][0], w[i][1] - w[i - 1][1]);
        }
        return total;
    }

    // Titik pada jarak d dari spawn: {x, y, arahX, arahY}
    private double[] pointAt(double d) {
        double[][] w = PathLayout.WAYPOINTS;
        for (int i = 1; i < w.length; i++) {
            double len = Math.hypot(w[i][0] - w[i - 1][0], w[i][1] - w[i - 1][1]);
            if (len <= 0) continue;
            if (d <= len || i == w.length - 1) {
                double dx = (w[i][0] - w[i - 1][0]) / len;
                double dy = (w[i][1] - w[i - 1][1]) / len;
                return new double[]{w[i - 1][0] + dx * d, w[i - 1][1] + dy * d, dx, dy};
            }
            d -= len;
        }
        return new double[]{w[0][0], w[0][1], 1, 0};
    }

    // Bagian jalur yang bergerak: panah arah musuh dan gerbang spawn
    private void drawAnimatedPath(Graphics2D g, double t) {
        // panah mengalir menuju Nexus mengikuti belokan jalur
        double total = pathLength();
        double off = (t * 40) % 40;
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (double d = off; d < total - 50; d += 40) {
            if (d < 20) continue;
            double a = 0.35 * Math.min(1, d / 80.0);
            double[] p = pointAt(d);
            double dx = p[2], dy = p[3];
            double nx = -dy, ny = dx; // normal
            g.setColor(new Color(60, 225, 245, (int) (255 * a * 0.6)));
            Path2D.Double chev = new Path2D.Double();
            chev.moveTo(p[0] - dx * 4 + nx * 8, p[1] - dy * 4 + ny * 8);
            chev.lineTo(p[0] + dx * 4, p[1] + dy * 4);
            chev.lineTo(p[0] - dx * 4 - nx * 8, p[1] - dy * 4 - ny * 8);
            g.draw(chev);
        }

        // gerbang spawn musuh
        double gy = PathLayout.spawnY();
        double pulse = 0.5 + 0.5 * Math.sin(t * 3);
        Color gate = new Color(255, 90, 80);
        Gfx.glow(g, 6, gy, 42, gate, 0.22 + 0.1 * pulse);
        g.setStroke(new BasicStroke(3f));
        g.setColor(Gfx.alpha(gate, 0.9));
        g.draw(new Ellipse2D.Double(-4, gy - 28, 20, 56));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10f, new float[]{6f, 5f}, (float) (t * 20)));
        g.setColor(new Color(255, 190, 170, 200));
        g.draw(new Ellipse2D.Double(1, gy - 21, 10, 42));
    }
}
