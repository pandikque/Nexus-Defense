package view;

import model.Enemy;
import model.Tower;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/**
 * Semua gambar sprite (Nexus, tower, musuh) dibuat dengan Java2D.
 * Kelas ini tidak menyimpan state dan tidak mengubah objek model:
 * semua animasi dihitung dari parameter waktu (time) dan fase gerak.
 */
final class SpriteRenderer {

    static final Color CYAN = new Color(40, 225, 245);

    private SpriteRenderer() { }

    static Color towerColor(String type) {
        switch (type) {
            case "RocketLauncher": return EffectManager.ROCKET_COLOR;
            case "TeslaTower": return EffectManager.TESLA_COLOR;
            case "IceTower": return EffectManager.ICE_COLOR;
            default: return EffectManager.PULSE_COLOR;
        }
    }

    // Posisi ujung senjata (tempat efek serangan keluar)
    static double[] muzzle(Tower t, double aim) {
        switch (t.getTowerType()) {
            case "TeslaTower":
                return new double[]{t.getX(), t.getY() - 27};
            case "IceTower":
                return new double[]{t.getX(), t.getY() - 18};
            case "RocketLauncher":
                return new double[]{t.getX() + Math.cos(aim) * 22, t.getY() + Math.sin(aim) * 22};
            default:
                return new double[]{t.getX() + Math.cos(aim) * 24, t.getY() + Math.sin(aim) * 24};
        }
    }

    // ================= NEXUS CORE =================

    static void drawNexus(Graphics2D g, double x, double y, double time,
                          double hpRatio, double hit) {
        hpRatio = Gfx.clamp01(hpRatio);
        double danger = 1 - hpRatio;
        double pulse = 0.5 + 0.5 * Math.sin(time * 2.2);
        Color core = Gfx.lerp(new Color(50, 225, 255), new Color(255, 80, 65), danger * danger * 1.2);
        double alarm = hpRatio < 0.3 ? 0.65 + 0.35 * Math.sin(time * 12) : 1.0;

        Graphics2D s = (Graphics2D) g.create();
        s.translate(x, y);

        // cahaya luar
        Gfx.glow(s, 0, 0, 68 + pulse * 6, core, (0.30 + 0.10 * pulse + hit * 0.3) * alarm);

        // pelat dasar segi enam
        Path2D.Double hex = Gfx.regular(6, 40, 0);
        s.setPaint(new GradientPaint(0, -40, new Color(58, 80, 100), 0, 40, new Color(18, 28, 40)));
        s.fill(hex);
        s.setStroke(new BasicStroke(2f));
        s.setColor(Gfx.alpha(core, 0.85));
        s.draw(hex);
        s.setColor(new Color(10, 16, 24, 235));
        s.fill(Gfx.regular(6, 33, 0));

        // 6 baut sudut
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            s.setColor(new Color(150, 180, 195));
            s.fill(new Ellipse2D.Double(Math.cos(a) * 36.5 - 1.6, Math.sin(a) * 36.5 - 1.6, 3.2, 3.2));
        }

        // cincin putus-putus berputar
        s.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{9f, 7f}, (float) (time * 28)));
        s.setColor(Gfx.alpha(core, 0.8 * alarm));
        s.draw(new Ellipse2D.Double(-30, -30, 60, 60));

        // busur energi berlawanan arah
        s.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        s.setColor(Gfx.alpha(core, 0.95 * alarm));
        for (int k = 0; k < 3; k++) {
            double start = -Math.toDegrees(time * 0.9) + k * 120;
            s.draw(new Arc2D.Double(-24, -24, 48, 48, start, 62, Arc2D.OPEN));
        }

        // 4 pylon
        for (int k = 0; k < 4; k++) {
            Graphics2D p = (Graphics2D) s.create();
            p.rotate(k * Math.PI / 2);
            p.setPaint(new GradientPaint(34, 0, new Color(86, 118, 140), 46, 0, new Color(38, 56, 72)));
            p.fill(new RoundRectangle2D.Double(35, -6.5, 11, 13, 4, 4));
            p.setStroke(new BasicStroke(1.2f));
            p.setColor(Gfx.alpha(core, 0.9));
            p.draw(new RoundRectangle2D.Double(35, -6.5, 11, 13, 4, 4));
            double led = 0.6 + 0.4 * Math.sin(time * 4 + k * 1.57);
            Gfx.glow(p, 41, 0, 7, core, 0.5 * led * alarm);
            p.setColor(Gfx.lerp(core, Color.WHITE, 0.5));
            p.fill(new Ellipse2D.Double(39.2, -1.8, 3.6, 3.6));
            p.dispose();
        }

        // kubah perisai
        s.setColor(Gfx.alpha(core, 0.06 + hit * 0.25));
        s.fill(new Ellipse2D.Double(-37, -37, 74, 74));

        // kristal inti: efek berputar dengan mengubah lebar
        double w = 0.35 + 0.65 * Math.abs(Math.cos(time * 0.9));
        double bob = Math.sin(time * 1.8) * 2;
        Gfx.glow(s, 0, bob, 24 + pulse * 4, core, 0.55 * alarm);
        Path2D.Double left = Gfx.poly(0, -24 + bob, -15 * w, bob, 0, 24 + bob);
        Path2D.Double right = Gfx.poly(0, -24 + bob, 15 * w, bob, 0, 24 + bob);
        s.setPaint(new GradientPaint(0, -24, Gfx.lerp(core, Color.BLACK, 0.45), 0, 24, Gfx.lerp(core, Color.BLACK, 0.7)));
        s.fill(left);
        s.setPaint(new GradientPaint(0, -24, Gfx.lerp(core, Color.WHITE, 0.55), 0, 24, core));
        s.fill(right);
        s.setStroke(new BasicStroke(1.2f));
        s.setColor(new Color(235, 255, 255, 210));
        s.draw(left);
        s.draw(right);
        s.setColor(new Color(255, 255, 255, 120));
        s.draw(new Line2D.Double(0, -24 + bob, 0, 24 + bob));
        Gfx.glow(s, 0, bob, 10 + pulse * 3, Color.WHITE, 0.85);
        s.setColor(Color.WHITE);
        s.fill(new Ellipse2D.Double(-2.6, bob - 2.6, 5.2, 5.2));

        // kilat saat Nexus terkena serangan
        if (hit > 0) {
            s.setColor(new Color(255, 255, 255, (int) (90 * hit)));
            s.fill(Gfx.regular(6, 40, 0));
        }
        s.dispose();

        // label + HP bar Nexus
        Graphics2D t = (Graphics2D) g.create();
        t.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = t.getFontMetrics();
        t.setColor(CYAN);
        t.drawString("NEXUS", (float) (x - fm.stringWidth("NEXUS") / 2.0), (float) (y + 55));
        t.setColor(new Color(8, 12, 18, 230));
        t.fill(new RoundRectangle2D.Double(x - 32, y + 60, 64, 6, 4, 4));
        t.setColor(hpColor(hpRatio));
        t.fill(new RoundRectangle2D.Double(x - 31, y + 61, 62 * hpRatio, 4, 3, 3));
        t.dispose();
    }

    static Color hpColor(double ratio) {
        if (ratio > 0.6) return new Color(65, 235, 125);
        if (ratio > 0.3) return new Color(240, 200, 60);
        return new Color(255, 65, 65);
    }

    // ================= TOWER =================

    static void drawTower(Graphics2D g, Tower tower, double time, double aim, double pulse) {
        String type = tower.getTowerType();
        Color c = towerColor(type);

        Graphics2D s = (Graphics2D) g.create();
        s.translate(tower.getX(), tower.getY());
        drawTowerBase(s, c);

        switch (type) {
            case "TeslaTower":
                drawTesla(s, c, pulse, time, System.identityHashCode(tower) % 997);
                break;
            case "IceTower":
                drawIce(s, c, pulse, time);
                break;
            case "RocketLauncher":
                drawRocket(s, c, aim, pulse, time);
                break;
            default:
                drawPulse(s, c, aim, pulse, time);
                break;
        }
        s.dispose();

        // level + nama
        Graphics2D t = (Graphics2D) g.create();
        t.setFont(new Font("SansSerif", Font.BOLD, 9));
        t.setColor(Color.WHITE);
        t.drawString("Lv." + tower.getLevel(), (float) tower.getX() - 11, (float) tower.getY() + 31);
        t.setFont(new Font("SansSerif", Font.BOLD, 8));
        t.setColor(c);
        String label = type.replace("Launcher", "").replace("Turret", "");
        t.drawString(label, (float) tower.getX() - 22, (float) tower.getY() + 41);
        t.dispose();
    }

    private static void drawTowerBase(Graphics2D s, Color c) {
        s.setColor(new Color(0, 0, 0, 90));
        s.fill(new Ellipse2D.Double(-19, 9, 38, 11));

        Path2D.Double oct = Gfx.regular(8, 19.5, Math.PI / 8);
        s.setPaint(new GradientPaint(0, -19, new Color(70, 92, 112), 0, 19, new Color(24, 36, 50)));
        s.fill(oct);
        s.setStroke(new BasicStroke(1.8f));
        s.setColor(Gfx.alpha(c, 0.85));
        s.draw(oct);

        s.setColor(new Color(14, 22, 32, 210));
        s.fill(new Ellipse2D.Double(-13, -13, 26, 26));
        s.setStroke(new BasicStroke(1f));
        s.setColor(Gfx.alpha(c, 0.35));
        s.draw(new Ellipse2D.Double(-13, -13, 26, 26));

        s.setColor(new Color(150, 175, 190));
        for (int k = 0; k < 4; k++) {
            double a = Math.PI / 4 + k * Math.PI / 2;
            s.fill(new Ellipse2D.Double(Math.cos(a) * 16 - 1.4, Math.sin(a) * 16 - 1.4, 2.8, 2.8));
        }
    }

    // PulseTurret: kubah dengan dua laras energi
    private static void drawPulse(Graphics2D s, Color c, double aim, double pulse, double time) {
        Graphics2D h = (Graphics2D) s.create();
        h.rotate(aim);
        double rec = pulse * 3;

        h.setPaint(new GradientPaint(-10, -10, new Color(100, 126, 146), 10, 10, new Color(40, 58, 74)));
        h.fill(new Ellipse2D.Double(-11, -11, 22, 22));
        h.setStroke(new BasicStroke(1.6f));
        h.setColor(Gfx.alpha(c, 0.9));
        h.draw(new Ellipse2D.Double(-11, -11, 22, 22));

        for (double sy : new double[]{-4.5, 4.5}) {
            h.setColor(new Color(172, 198, 214));
            h.fill(new RoundRectangle2D.Double(3 - rec, sy - 2, 16, 4, 2, 2));
            h.setColor(new Color(70, 90, 106));
            h.fill(new RoundRectangle2D.Double(3 - rec, sy - 0.5, 16, 1, 1, 1));
            h.setColor(c);
            h.fill(new RoundRectangle2D.Double(17 - rec, sy - 2.5, 4, 5, 2, 2));
            Gfx.glow(h, 20 - rec, sy, 6 + pulse * 7, c, 0.30 + pulse * 0.6);
        }

        h.setPaint(new GradientPaint(-9, -8, new Color(120, 146, 164), 5, 8, new Color(52, 70, 86)));
        h.fill(new RoundRectangle2D.Double(-9, -8, 14, 16, 5, 5));
        h.setColor(new Color(20, 30, 42));
        h.setStroke(new BasicStroke(1f));
        h.draw(new RoundRectangle2D.Double(-9, -8, 14, 16, 5, 5));

        Gfx.glow(h, -1, 0, 10, c, 0.35 + 0.15 * Math.sin(time * 5) + pulse * 0.4);
        h.setColor(c);
        h.fill(new Ellipse2D.Double(-4, -4, 8, 8));
        h.setColor(Color.WHITE);
        h.fill(new Ellipse2D.Double(-1.8, -1.8, 3.6, 3.6));
        h.dispose();
    }

    // RocketLauncher: peluncur roket ganda
    private static void drawRocket(Graphics2D s, Color c, double aim, double pulse, double time) {
        Graphics2D h = (Graphics2D) s.create();
        h.rotate(aim);
        double rec = pulse * 4;

        RoundRectangle2D.Double rear = new RoundRectangle2D.Double(-12, -11, 17, 22, 5, 5);
        h.setPaint(new GradientPaint(0, -11, new Color(96, 82, 72), 0, 11, new Color(46, 40, 36)));
        h.fill(rear);
        h.setStroke(new BasicStroke(1.4f));
        h.setColor(Gfx.alpha(c, 0.85));
        h.draw(rear);

        // strip bahaya
        Graphics2D hz = (Graphics2D) h.create();
        hz.clip(new RoundRectangle2D.Double(-11.5, -10.5, 5, 21, 3, 3));
        hz.setStroke(new BasicStroke(2.2f));
        hz.setColor(Gfx.alpha(c, 0.9));
        for (int k = -14; k < 14; k += 5) {
            hz.draw(new Line2D.Double(-12, k, -6, k + 6));
        }
        hz.dispose();

        for (double sy : new double[]{-5.5, 5.5}) {
            RoundRectangle2D.Double tube = new RoundRectangle2D.Double(-4 - rec, sy - 4, 22, 8, 3, 3);
            h.setColor(new Color(30, 36, 44));
            h.fill(tube);
            h.setStroke(new BasicStroke(1.3f));
            h.setColor(Gfx.alpha(c, 0.8));
            h.draw(tube);
            // roket di dalam tabung
            h.setColor(new Color(205, 210, 215));
            h.fill(new RoundRectangle2D.Double(4 - rec, sy - 2.4, 8, 4.8, 2, 2));
            h.setColor(new Color(230, 70, 60));
            h.fill(Gfx.poly(12 - rec, sy - 2.4, 18 - rec, sy, 12 - rec, sy + 2.4));
            Gfx.glow(h, 17 - rec, sy, 4 + pulse * 9, c, pulse * 0.85);
        }

        double led = 0.6 + 0.4 * Math.sin(time * 4);
        Gfx.glow(h, -7, 0, 7, c, 0.5 * led);
        h.setColor(Gfx.lerp(c, Color.WHITE, 0.4));
        h.fill(new Ellipse2D.Double(-8.7, -1.7, 3.4, 3.4));
        h.dispose();
    }

    // TeslaTower: menara kumparan dengan bola listrik
    private static void drawTesla(Graphics2D s, Color c, double pulse, double time, int seed) {
        // kolom
        Path2D.Double col = Gfx.poly(-6, 5, 6, 5, 3.5, -20, -3.5, -20);
        s.setPaint(new LinearGradientPaint(new Point2D.Double(-6, 0), new Point2D.Double(6, 0),
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(44, 58, 78), new Color(118, 138, 160), new Color(40, 52, 70)}));
        s.fill(col);
        s.setColor(new Color(16, 24, 34));
        s.setStroke(new BasicStroke(1f));
        s.draw(col);

        // lilitan kumparan
        for (int i = 0; i < 3; i++) {
            double y = -1 - i * 7;
            double w = 9 - i * 1.5;
            Ellipse2D.Double ring = new Ellipse2D.Double(-w, y - 2.8, w * 2, 5.6);
            s.setColor(new Color(28, 38, 54));
            s.fill(ring);
            s.setStroke(new BasicStroke(1.5f));
            s.setColor(Gfx.alpha(c, 0.9));
            s.draw(ring);
        }

        // dua capit
        double flick = 0.5 + 0.5 * Math.sin(time * 13 + seed);
        for (int sg = -1; sg <= 1; sg += 2) {
            Path2D.Double prong = new Path2D.Double();
            prong.moveTo(sg * 5, -16);
            prong.quadTo(sg * 12, -20, sg * 8.5, -28);
            s.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            s.setColor(new Color(150, 165, 188));
            s.draw(prong);
            Gfx.glow(s, sg * 8.5, -28, 5, c, 0.6 * flick);
            s.setColor(Gfx.lerp(c, Color.WHITE, 0.5));
            s.fill(new Ellipse2D.Double(sg * 8.5 - 1.5, -29.5, 3, 3));
        }

        // cahaya bola
        Gfx.glow(s, 0, -27, 18 + pulse * 11, c, 0.30 + 0.12 * flick + pulse * 0.55);

        // percikan listrik diam (berkedip, deterministik per waktu)
        Random r = new Random(((long) (time * 9)) * 7919L + seed);
        s.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int sg = -1; sg <= 1; sg += 2) {
            if (r.nextDouble() < 0.4 && pulse < 0.2) continue;
            Path2D.Double arc = new Path2D.Double();
            arc.moveTo(0, -27);
            double px = 0, py = -27;
            for (int k = 1; k <= 3; k++) {
                double f = k / 3.0;
                double nx = sg * 8.5 * f + (r.nextDouble() - 0.5) * 5;
                double ny = -27 - 1 * f + (r.nextDouble() - 0.5) * 5;
                if (k == 3) { nx = sg * 8.5; ny = -28; }
                arc.lineTo(nx, ny);
                px = nx; py = ny;
            }
            s.setColor(new Color(235, 215, 255, 200));
            s.draw(arc);
        }

        // bola
        s.setPaint(new RadialGradientPaint(new Point2D.Double(-2, -29.5), 9f,
                new Point2D.Double(-2.5, -30), new float[]{0f, 0.45f, 1f},
                new Color[]{Color.WHITE, c, new Color(60, 25, 100)},
                java.awt.MultipleGradientPaint.CycleMethod.NO_CYCLE));
        s.fill(new Ellipse2D.Double(-7, -34, 14, 14));
        s.setColor(new Color(235, 220, 255, 190));
        s.setStroke(new BasicStroke(1f));
        s.draw(new Ellipse2D.Double(-7, -34, 14, 14));
    }

    // IceTower: formasi kristal es melayang
    private static void drawIce(Graphics2D s, Color c, double pulse, double time) {
        double bob = Math.sin(time * 2.2) * 1.6;

        // bekuan di pinggir pelat
        s.setStroke(new BasicStroke(1.4f));
        s.setColor(Gfx.alpha(c, 0.5));
        s.draw(new Ellipse2D.Double(-15, -15, 30, 30));
        s.setColor(new Color(225, 248, 255, 200));
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3 + 0.5;
            double bx = Math.cos(a) * 15, by = Math.sin(a) * 15;
            s.fill(Gfx.poly(bx + Math.cos(a) * 5, by + Math.sin(a) * 5,
                    bx - Math.sin(a) * 2.2, by + Math.cos(a) * 2.2,
                    bx + Math.sin(a) * 2.2, by - Math.cos(a) * 2.2));
        }

        Gfx.glow(s, 0, -15 + bob, 24, c, 0.25 + pulse * 0.5);

        // pecahan samping
        Path2D.Double sl = Gfx.poly(-5, -2, -13, -16, -10.5, -1);
        Path2D.Double sr = Gfx.poly(5, -2, 12.5, -14, 10, -1);
        for (Path2D.Double shard : new Path2D.Double[]{sl, sr}) {
            s.setPaint(new GradientPaint(0, -16, new Color(235, 252, 255, 230), 0, 0, new Color(70, 180, 235, 220)));
            s.fill(shard);
            s.setColor(new Color(200, 245, 255, 230));
            s.setStroke(new BasicStroke(1f));
            s.draw(shard);
        }

        // kristal utama
        Path2D.Double main = Gfx.poly(0, -34 + bob, 7, -22 + bob, 6, -6 + bob, 0, 2 + bob, -6, -6 + bob, -7, -22 + bob);
        s.setPaint(new GradientPaint(0, -34 + (float) bob, new Color(235, 253, 255, 240),
                0, 2 + (float) bob, new Color(55, 170, 235, 225)));
        s.fill(main);
        s.setColor(new Color(20, 120, 190, 80));
        s.fill(Gfx.poly(0, -34 + bob, 7, -22 + bob, 6, -6 + bob, 0, 2 + bob));
        s.setStroke(new BasicStroke(1.2f));
        s.setColor(new Color(215, 250, 255, 240));
        s.draw(main);
        s.setColor(new Color(255, 255, 255, 130));
        s.draw(new Line2D.Double(0, -34 + bob, 0, 2 + bob));
        s.draw(new Line2D.Double(-7, -22 + bob, 6, -6 + bob));

        // kristal kecil mengorbit
        for (int k = 0; k < 6; k++) {
            double a = time * 1.4 + k * Math.PI / 3;
            double ox = Math.cos(a) * 17;
            double oy = -14 + bob * 0.5 + Math.sin(a) * 6;
            double sz = Math.sin(a) > 0 ? 2.8 : 2.0;
            s.setColor(new Color(230, 252, 255, Math.sin(a) > 0 ? 235 : 150));
            s.fill(Gfx.poly(ox, oy - sz, ox + sz * 0.7, oy, ox, oy + sz, ox - sz * 0.7, oy));
        }
    }

    // ================= ENEMY =================

    static void drawEnemy(Graphics2D g, Enemy enemy, double phase, double flash, double time) {
        String type = enemy.getClass().getSimpleName();
        Graphics2D s = (Graphics2D) g.create();
        s.translate(enemy.getX(), enemy.getY());

        double cx, cy, rx, ry;
        if ("ScoutDrone".equals(type)) {
            drawScout(s, phase);
            cx = 0; cy = -9; rx = 15; ry = 12;
        } else if ("HeavyMech".equals(type)) {
            Graphics2D m = (Graphics2D) s.create();
            m.scale(1.25, 1.25);
            drawMech(m, phase, time);
            m.dispose();
            cx = 0; cy = -3; rx = 24; ry = 27;
        } else {
            drawBot(s, phase);
            cx = 0; cy = -1; rx = 14; ry = 20;
        }

        if (enemy.isSlowed()) {
            drawFrost(s, cx, cy, rx, ry, time);
        }
        if (flash > 0) {
            s.setColor(new Color(255, 255, 255, (int) (150 * Gfx.clamp01(flash))));
            s.fill(new Ellipse2D.Double(cx - rx * 0.8, cy - ry * 0.85, rx * 1.6, ry * 1.7));
        }
        s.dispose();
    }

    // Efek beku: lapisan es biru + duri kristal
    private static void drawFrost(Graphics2D s, double cx, double cy, double rx, double ry, double time) {
        double sh = 0.5 + 0.5 * Math.sin(time * 5);
        s.setColor(new Color(130, 215, 255, (int) (62 + 22 * sh)));
        s.fill(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        s.setStroke(new BasicStroke(1.3f));
        s.setColor(new Color(190, 240, 255, 190));
        s.draw(new Ellipse2D.Double(cx - rx, cy - ry, rx * 2, ry * 2));
        s.setColor(new Color(225, 250, 255, 215));
        for (int k = 0; k < 7; k++) {
            double a = k * Math.PI * 2 / 7 + 0.3;
            double bx = cx + Math.cos(a) * rx, by = cy + Math.sin(a) * ry;
            double dx = Math.cos(a), dy = Math.sin(a);
            double len = 5 + (k % 3) * 2;
            s.fill(Gfx.poly(bx - dy * 1.8, by + dx * 1.8,
                    bx + dx * len, by + dy * len,
                    bx + dy * 1.8, by - dx * 1.8));
        }
    }

    // ScoutDrone: drone melayang dengan rotor berputar
    private static void drawScout(Graphics2D s, double phase) {
        Color glow = new Color(255, 225, 75);
        double bob = Math.sin(phase * 2) * 2.0;
        double cy = -8 + bob;

        s.setColor(new Color(0, 0, 0, 75));
        s.fill(new Ellipse2D.Double(-8 + bob * 0.5, 12, 16 - bob, 5));

        // thruster belakang
        double fl = 0.5 + 0.5 * Math.sin(phase * 30);
        Gfx.glow(s, -12, cy, 8, new Color(255, 150, 60), 0.55);
        s.setColor(new Color(255, 170, 70, 210));
        s.fill(Gfx.poly(-10, cy - 2, -15 - fl * 4, cy, -10, cy + 2));

        // rotor
        for (int sg = -1; sg <= 1; sg += 2) {
            double mx = sg * 7.5;
            s.setStroke(new BasicStroke(1.5f));
            s.setColor(new Color(110, 125, 140));
            s.draw(new Line2D.Double(mx * 0.8, cy - 4, mx * 1.2, cy - 9));
            double bw = 18 * Math.max(0.3, Math.abs(Math.cos(phase * 14 + sg)));
            s.setColor(new Color(205, 220, 230, 120));
            s.fill(new Ellipse2D.Double(mx * 1.2 - bw / 2, cy - 11.5, bw, 3.2));
            s.setColor(new Color(60, 70, 82));
            s.fill(new Ellipse2D.Double(mx * 1.2 - 1.6, cy - 10.5, 3.2, 2.2));
        }

        // badan
        Ellipse2D.Double pod = new Ellipse2D.Double(-11, cy - 5.5, 22, 11);
        s.setPaint(new GradientPaint(0, (float) (cy - 5.5), new Color(252, 220, 100),
                0, (float) (cy + 5.5), new Color(190, 125, 35)));
        s.fill(pod);
        s.setColor(new Color(45, 55, 68));
        s.fill(new java.awt.geom.Arc2D.Double(-11, cy - 5.5, 22, 11, 180, 180, java.awt.geom.Arc2D.CHORD));
        s.setStroke(new BasicStroke(1.2f));
        s.setColor(new Color(70, 52, 25));
        s.draw(pod);

        // antena
        s.setStroke(new BasicStroke(1f));
        s.setColor(new Color(150, 165, 178));
        s.draw(new Line2D.Double(-3, cy - 5, -5, cy - 11));
        s.setColor(glow);
        s.fill(new Ellipse2D.Double(-6.5, cy - 12.5, 3, 3));

        // mata sensor
        Gfx.glow(s, 6, cy, 9, new Color(255, 70, 55), 0.5);
        s.setColor(new Color(25, 15, 15));
        s.fill(new Ellipse2D.Double(2.6, cy - 3.4, 6.8, 6.8));
        s.setColor(new Color(255, 80, 60));
        s.fill(new Ellipse2D.Double(3.8, cy - 2.2, 4.4, 4.4));
        s.setColor(Color.WHITE);
        s.fill(new Ellipse2D.Double(5.6, cy - 1.6, 1.6, 1.6));
    }

    // AssaultBot: robot bipedal dengan meriam lengan
    private static void drawBot(Graphics2D s, double phase) {
        Color body = new Color(228, 118, 66);
        Color glow = new Color(255, 150, 70);
        double sw = Math.sin(phase * 2);
        double bob = -Math.abs(Math.cos(phase * 2)) * 1.6;

        s.setColor(new Color(0, 0, 0, 85));
        s.fill(new Ellipse2D.Double(-12, 14, 24, 6));

        // kaki
        for (int sd = -1; sd <= 1; sd += 2) {
            Graphics2D l = (Graphics2D) s.create();
            l.translate(sd * 4.2, 6 + bob);
            l.rotate(sd * sw * 0.55);
            l.setColor(new Color(62, 80, 96));
            l.fill(new RoundRectangle2D.Double(-2.7, 0, 5.4, 10, 2, 2));
            l.setColor(new Color(100, 120, 135));
            l.fill(new RoundRectangle2D.Double(-3.4, 8.6, 8, 4, 2, 2));
            l.dispose();
        }

        // backpack + exhaust
        s.setColor(new Color(52, 66, 82));
        s.fill(new RoundRectangle2D.Double(-14, -9 + bob, 6, 11, 2, 2));
        Gfx.glow(s, -14, -3 + bob, 6, glow, 0.35 + 0.15 * Math.sin(phase * 20));

        // lengan belakang
        s.setColor(new Color(58, 72, 88));
        s.fill(new RoundRectangle2D.Double(-2, -6 + bob, 5, 11, 2, 2));

        // torso
        RoundRectangle2D.Double torso = new RoundRectangle2D.Double(-9, -10 + bob, 18, 17, 5, 5);
        s.setPaint(new GradientPaint(0, (float) (-10 + bob), Gfx.lerp(body, Color.WHITE, 0.2),
                0, (float) (7 + bob), Gfx.lerp(body, Color.BLACK, 0.45)));
        s.fill(torso);
        s.setStroke(new BasicStroke(1.2f));
        s.setColor(new Color(34, 42, 54));
        s.draw(torso);
        s.setColor(new Color(34, 46, 60));
        s.fill(new RoundRectangle2D.Double(-6, -7 + bob, 12, 7, 2, 2));
        s.setColor(glow);
        s.fill(new RoundRectangle2D.Double(-4, -4.5 + bob, 8, 1.8, 1, 1));

        // kepala + visor
        s.setColor(new Color(82, 102, 120));
        s.fill(new RoundRectangle2D.Double(-5, -18 + bob, 12, 9, 3, 3));
        Gfx.glow(s, 3, -13.5 + bob, 7, glow, 0.5);
        s.setColor(glow);
        s.fill(new RoundRectangle2D.Double(0, -15 + bob, 7, 3, 1.5, 1.5));
        s.setColor(Color.WHITE);
        s.fill(new RoundRectangle2D.Double(4, -14.5 + bob, 2, 2, 1, 1));

        // lengan depan + meriam
        s.setColor(new Color(70, 84, 98));
        s.fill(new RoundRectangle2D.Double(3, -7 + bob, 6, 7, 2, 2));
        s.setColor(new Color(52, 62, 76));
        s.fill(new RoundRectangle2D.Double(6, -5 + bob, 14, 4, 2, 2));
        s.setColor(glow);
        s.fill(new RoundRectangle2D.Double(18, -5.5 + bob, 3, 5, 1.5, 1.5));
        Gfx.glow(s, 20.5, -3 + bob, 5, glow, 0.5);
    }

    // HeavyMech: mech lapis baja besar (digambar pada skala 1.0 lalu diperbesar pemanggil)
    private static void drawMech(Graphics2D s, double phase, double time) {
        Color body = new Color(195, 65, 75);
        Color glow = new Color(255, 80, 85);
        double sw = Math.sin(phase * 2);
        double bob = -Math.abs(Math.cos(phase * 2)) * 1.2;

        s.setColor(new Color(0, 0, 0, 95));
        s.fill(new Ellipse2D.Double(-17, 15, 34, 7));

        // kaki
        for (int sd = -1; sd <= 1; sd += 2) {
            Graphics2D l = (Graphics2D) s.create();
            l.translate(sd * 7, 4 + bob);
            l.rotate(sd * sw * 0.38);
            l.setColor(new Color(74, 42, 48));
            l.fill(new RoundRectangle2D.Double(-4.5, 0, 9, 9, 3, 3));
            l.translate(0, 8);
            l.rotate(-sd * sw * 0.2);
            l.setColor(new Color(92, 52, 58));
            l.fill(new RoundRectangle2D.Double(-4, 0, 8, 8, 3, 3));
            l.setColor(new Color(112, 124, 135));
            l.fill(new RoundRectangle2D.Double(-6.5, 6.5, 13, 4.5, 2, 2));
            l.dispose();
        }

        // lengan kiri (tinju)
        s.setColor(new Color(82, 92, 104));
        s.fill(new RoundRectangle2D.Double(-21, -5 + bob, 8, 14, 3, 3));
        s.setColor(new Color(60, 68, 78));
        s.fill(new RoundRectangle2D.Double(-22, 6 + bob, 10, 6, 3, 3));

        // torso
        Path2D.Double torso = Gfx.poly(-13, -11 + bob, 13, -11 + bob, 10, 8 + bob, -10, 8 + bob);
        s.setPaint(new GradientPaint(0, (float) (-11 + bob), Gfx.lerp(body, Color.WHITE, 0.15),
                0, (float) (8 + bob), new Color(100, 28, 38)));
        s.fill(torso);
        s.setStroke(new BasicStroke(1.4f));
        s.setColor(new Color(38, 12, 18));
        s.draw(torso);
        s.setColor(new Color(255, 170, 170, 90));
        s.draw(new Line2D.Double(-9, 3 + bob, 9, 3 + bob));

        // reaktor dada
        double rp = 0.5 + 0.5 * Math.sin(time * 4);
        Gfx.glow(s, 0, -3 + bob, 10, glow, 0.3 + 0.25 * rp);
        s.setColor(new Color(40, 14, 18));
        s.fill(new Ellipse2D.Double(-5, -8 + bob, 10, 10));
        s.setColor(glow);
        s.fill(new Ellipse2D.Double(-3.6, -6.6 + bob, 7.2, 7.2));
        s.setColor(Color.WHITE);
        s.fill(new Ellipse2D.Double(-1.6, -4.6 + bob, 3.2, 3.2));

        // bahu berduri
        for (int sd = -1; sd <= 1; sd += 2) {
            double px = sd < 0 ? -20.5 : 10.5;
            s.setPaint(new GradientPaint((float) px, (float) (-16 + bob), new Color(150, 48, 58),
                    (float) px, (float) (-6 + bob), new Color(88, 24, 32)));
            s.fill(new RoundRectangle2D.Double(px, -16 + bob, 10, 10, 3, 3));
            s.setColor(new Color(38, 12, 18));
            s.setStroke(new BasicStroke(1f));
            s.draw(new RoundRectangle2D.Double(px, -16 + bob, 10, 10, 3, 3));
            double cxp = px + 5;
            s.setColor(new Color(200, 205, 212));
            s.fill(Gfx.poly(cxp - 2.5, -16 + bob, cxp, -22 + bob, cxp + 2.5, -16 + bob));
        }

        // kepala
        s.setColor(new Color(72, 62, 68));
        s.fill(new RoundRectangle2D.Double(-5, -20 + bob, 11, 8, 3, 3));
        Gfx.glow(s, 2, -16 + bob, 8, glow, 0.5);
        s.setColor(glow);
        s.fill(new RoundRectangle2D.Double(-3, -17.5 + bob, 9, 2.6, 1.3, 1.3));

        // meriam kanan
        s.setColor(new Color(62, 70, 82));
        s.fill(new RoundRectangle2D.Double(11, -6 + bob, 17, 6, 2, 2));
        s.setColor(new Color(40, 46, 56));
        s.fill(new RoundRectangle2D.Double(24, -7.5 + bob, 5, 9, 2, 2));
        s.setColor(glow);
        s.fill(new RoundRectangle2D.Double(28, -5.5 + bob, 2, 5, 1, 1));
        Gfx.glow(s, 30, -3 + bob, 7, glow, 0.5);
    }

    // Health bar musuh (digambar terpisah agar selalu di atas sprite)
    static void drawEnemyBar(Graphics2D g, Enemy e) {
        String type = e.getClass().getSimpleName();
        double w, top;
        if ("HeavyMech".equals(type)) { w = 40; top = -43; }
        else if ("ScoutDrone".equals(type)) { w = 28; top = -27; }
        else { w = 32; top = -30; }

        double max = Math.max(1, e.getMaxHp());
        double ratio = Gfx.clamp01(e.getHp() / max);
        double x = e.getX() - w / 2, y = e.getY() + top;

        g.setColor(new Color(8, 12, 18, 225));
        g.fill(new RoundRectangle2D.Double(x - 1, y - 1, w + 2, 6, 4, 4));
        if (ratio > 0) {
            g.setColor(hpColor(ratio));
            g.fill(new RoundRectangle2D.Double(x, y, w * ratio, 4, 3, 3));
            g.setColor(new Color(255, 255, 255, 70));
            g.fill(new RoundRectangle2D.Double(x, y, w * ratio, 1.5, 2, 2));
        }
    }
}
