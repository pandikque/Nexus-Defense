package view;

import interfaces.AttackListener;
import model.Enemy;
import model.RocketLauncher;
import model.Tower;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Mengelola semua efek serangan (peluru energi, petir, roket, ledakan, es).
 *
 * Kelas ini HANYA visual. Damage tetap dihitung oleh model (Tower.attack),
 * EffectManager hanya menerima laporan "tower X baru menyerang target Y"
 * lewat AttackListener lalu menggambar animasinya.
 *
 * Thread: onTowerAttack() dan update() dipanggil dari game loop,
 * render() dipanggil dari Event Dispatch Thread, jadi semua method disinkronkan.
 */
public class EffectManager implements AttackListener {

    static final Color PULSE_COLOR = new Color(75, 240, 145);
    static final Color TESLA_COLOR = new Color(185, 115, 255);
    static final Color ROCKET_COLOR = new Color(255, 145, 65);
    static final Color ICE_COLOR = new Color(75, 220, 255);

    private static final int MAX_PARTICLES = 450;

    private final Random rnd = new Random();
    private final List<Effect> effects = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();

    // Arah bidik tiap tower (radian) dan "denyut tembak" 1 -> 0 setelah menembak
    private final Map<Tower, Double> aims = new HashMap<>();
    private final Map<Tower, Double> pulses = new HashMap<>();

    private double clock = 0;

    // ================= API PUBLIK =================

    public synchronized double getAim(Tower tower) {
        Double a = aims.get(tower);
        return a == null ? -Math.PI / 2 : a;
    }

    public synchronized void setAim(Tower tower, double angle) {
        aims.put(tower, angle);
    }

    public synchronized double getPulse(Tower tower) {
        Double p = pulses.get(tower);
        return p == null ? 0 : p;
    }

    @Override
    public synchronized void onTowerAttack(Tower tower, List<Enemy> targets) {
        if (tower == null || targets == null || targets.isEmpty()) return;
        Enemy first = targets.get(0);
        if (first == null) return;

        pulses.put(tower, 1.0);

        double aim = Math.atan2(first.getY() - tower.getY(),
                first.getX() - tower.getX());

        switch (tower.getTowerType()) {
            case "TeslaTower": {
                double[] m = SpriteRenderer.muzzle(tower, 0);
                effects.add(new Lightning(m[0], m[1], targets));
                break;
            }
            case "RocketLauncher": {
                aims.put(tower, aim);
                double[] m = SpriteRenderer.muzzle(tower, aim);
                double radius = (tower instanceof RocketLauncher)
                        ? ((RocketLauncher) tower).getSplashRadius() : 60;
                effects.add(new Flash(m[0], m[1], aim, ROCKET_COLOR));
                effects.add(new Rocket(m[0], m[1], aim, first, radius));
                for (int i = 0; i < 7; i++) {
                    double a = aim + (rnd.nextDouble() - 0.5) * 0.9;
                    double s = 30 + rnd.nextDouble() * 70;
                    particle(m[0], m[1], Math.cos(a) * s, Math.sin(a) * s,
                            0.5 + rnd.nextDouble() * 0.4, 4, 11,
                            new Color(150, 150, 155), 0.55, 2.2, 0, true, false);
                }
                break;
            }
            case "IceTower": {
                double[] m = SpriteRenderer.muzzle(tower, 0);
                effects.add(new IceShard(m[0], m[1], first));
                break;
            }
            default: { // PulseTurret
                aims.put(tower, aim);
                double[] m = SpriteRenderer.muzzle(tower, aim);
                effects.add(new Flash(m[0], m[1], aim, PULSE_COLOR));
                effects.add(new Bolt(m[0], m[1], first, PULSE_COLOR));
                break;
            }
        }
    }

    // Ledakan kecil saat musuh hancur
    public synchronized void spawnDeath(double x, double y, String enemyType) {
        double r = "HeavyMech".equals(enemyType) ? 46
                : "ScoutDrone".equals(enemyType) ? 24 : 32;
        effects.add(new Explosion(x, y, r, false));
    }

    // Percikan saat musuh menabrak Nexus
    public synchronized void spawnNexusHit(double x, double y) {
        effects.add(new Explosion(x, y, 26, false));
        impact(x, y, new Color(60, 225, 255), 10);
    }

    public synchronized void update(double dt) {
        clock += dt;

        for (Map.Entry<Tower, Double> e : pulses.entrySet()) {
            e.setValue(Math.max(0, e.getValue() - dt * 4.0));
        }

        for (int i = 0; i < effects.size(); ) {
            if (effects.get(i).update(dt)) {
                i++;
            } else {
                effects.remove(i);
            }
        }

        for (int i = 0; i < particles.size(); ) {
            Particle p = particles.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                particles.remove(i);
                continue;
            }
            double drag = Math.max(0, 1 - p.drag * dt);
            p.vx *= drag;
            p.vy = p.vy * drag + p.gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            i++;
        }
    }

    public synchronized void render(Graphics2D g) {
        Graphics2D s = (Graphics2D) g.create();
        for (Particle p : particles) {
            if (p.smoke) drawParticle(s, p);
        }
        for (Effect e : effects) {
            e.render(s);
        }
        for (Particle p : particles) {
            if (!p.smoke) drawParticle(s, p);
        }
        s.dispose();
    }

    // ================= PARTIKEL =================

    private static class Particle {
        double x, y, vx, vy, life, maxLife, size0, size1, drag, gravity, a0;
        Color color;
        boolean streak, smoke;
    }

    private void particle(double x, double y, double vx, double vy, double life,
                          double size0, double size1, Color color,
                          double drag, double gravity, double unused,
                          boolean smoke, boolean streak) {
        if (particles.size() >= MAX_PARTICLES) return;
        Particle p = new Particle();
        p.x = x; p.y = y; p.vx = vx; p.vy = vy;
        p.life = life; p.maxLife = life;
        p.size0 = size0; p.size1 = size1;
        p.color = color; p.drag = drag; p.gravity = gravity;
        p.smoke = smoke; p.streak = streak;
        p.a0 = smoke ? 0.45 : 1.0;
        particles.add(p);
    }

    private void drawParticle(Graphics2D g, Particle p) {
        double k = Gfx.clamp01(p.life / p.maxLife);          // 1 -> 0
        double size = p.size1 + (p.size0 - p.size1) * k;
        double a = Math.pow(k, 0.8) * p.a0;
        if (p.streak) {
            g.setStroke(new BasicStroke((float) Math.max(1, size),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Gfx.alpha(p.color, a));
            g.draw(new Line2D.Double(p.x, p.y, p.x - p.vx * 0.045, p.y - p.vy * 0.045));
        } else if (p.smoke) {
            Gfx.glow(g, p.x, p.y, size, p.color, a);
        } else {
            g.setColor(Gfx.alpha(p.color, a));
            g.fill(new Ellipse2D.Double(p.x - size / 2, p.y - size / 2, size, size));
        }
    }

    // Kilatan + percikan di titik tumbukan
    private void impact(double x, double y, Color c, int sparks) {
        effects.add(new ImpactFlash(x, y, c));
        for (int i = 0; i < sparks; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double s = 60 + rnd.nextDouble() * 160;
            particle(x, y, Math.cos(a) * s, Math.sin(a) * s,
                    0.2 + rnd.nextDouble() * 0.25, 2.2, 0.8,
                    Gfx.lerp(c, Color.WHITE, 0.5), 3.5, 0, 0, false, true);
        }
    }

    // ================= BASE EFFECT =================

    private abstract class Effect {
        // true = masih hidup
        abstract boolean update(double dt);
        abstract void render(Graphics2D g);
    }

    // ---- Kilatan moncong ----
    private class Flash extends Effect {
        final double x, y, ang; final Color c; double t = 0;
        Flash(double x, double y, double ang, Color c) {
            this.x = x; this.y = y; this.ang = ang; this.c = c;
        }
        boolean update(double dt) { t += dt; return t < 0.1; }
        void render(Graphics2D g) {
            double k = 1 - t / 0.1;
            Gfx.glow(g, x, y, 15 * (0.6 + 0.4 * k), c, 0.8 * k);
            Graphics2D h = (Graphics2D) g.create();
            h.translate(x, y);
            h.rotate(ang);
            h.setPaint(Gfx.alpha(Color.WHITE, 0.9 * k));
            h.fill(Gfx.poly(0, -2.5, 15 * k + 4, 0, 0, 2.5));
            h.dispose();
        }
    }

    // ---- Kilatan tumbukan ----
    private class ImpactFlash extends Effect {
        final double x, y; final Color c; double t = 0;
        ImpactFlash(double x, double y, Color c) { this.x = x; this.y = y; this.c = c; }
        boolean update(double dt) { t += dt; return t < 0.22; }
        void render(Graphics2D g) {
            double k = t / 0.22;
            Gfx.glow(g, x, y, 8 + 14 * k, c, 0.85 * (1 - k));
            g.setStroke(new BasicStroke((float) (2.2 * (1 - k) + 0.5)));
            g.setColor(Gfx.alpha(Color.WHITE, 0.8 * (1 - k)));
            double r = 4 + 16 * k;
            g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        }
    }

    // ---- PulseTurret: tembakan energi ----
    private class Bolt extends Effect {
        double x, y, tx, ty, dx = 1, dy = 0, life = 0;
        final Enemy target; final Color c;
        Bolt(double x, double y, Enemy target, Color c) {
            this.x = x; this.y = y; this.target = target; this.c = c;
            this.tx = target.getX(); this.ty = target.getY();
        }
        boolean update(double dt) {
            life += dt;
            tx = target.getX();
            ty = target.getY();
            double ex = tx - x, ey = ty - y;
            double d = Math.hypot(ex, ey);
            double step = 720 * dt;
            if (d <= step + 4 || life > 1.5) {
                impact(tx, ty, c, 8);
                return false;
            }
            dx = ex / d; dy = ey / d;
            x += dx * step; y += dy * step;
            if (rnd.nextDouble() < 0.6) {
                particle(x - dx * 8, y - dy * 8,
                        (rnd.nextDouble() - 0.5) * 30, (rnd.nextDouble() - 0.5) * 30,
                        0.18, 3.2, 0.5, c, 2, 0, 0, false, false);
            }
            return true;
        }
        void render(Graphics2D g) {
            double len = 24;
            double x0 = x - dx * len, y0 = y - dy * len;
            g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setPaint(new GradientPaint((float) x0, (float) y0, Gfx.alpha(c, 0),
                    (float) x, (float) y, Gfx.alpha(c, 0.28)));
            g.draw(new Line2D.Double(x0, y0, x, y));
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setPaint(new GradientPaint((float) x0, (float) y0, Gfx.alpha(c, 0),
                    (float) x, (float) y, Gfx.alpha(c, 0.9)));
            g.draw(new Line2D.Double(x0, y0, x, y));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Color.WHITE);
            g.draw(new Line2D.Double(x - dx * 9, y - dy * 9, x, y));
            Gfx.glow(g, x, y, 11, c, 0.65);
        }
    }

    // ---- TeslaTower: petir berantai ----
    private class Lightning extends Effect {
        static final double LIFE = 0.32;
        final double ox, oy;
        final List<Enemy> targets;
        final double[] tx, ty;
        final List<double[]> paths = new ArrayList<>();
        double t = 0, regen = 0;

        Lightning(double ox, double oy, List<Enemy> targets) {
            this.ox = ox; this.oy = oy;
            this.targets = new ArrayList<>(targets);
            tx = new double[this.targets.size()];
            ty = new double[this.targets.size()];
            rebuild();
            for (int i = 0; i < tx.length; i++) {
                impact(tx[i], ty[i], TESLA_COLOR, 5);
            }
        }

        void rebuild() {
            paths.clear();
            double px = ox, py = oy;
            for (int i = 0; i < tx.length; i++) {
                Enemy e = targets.get(i);
                if (e != null) { tx[i] = e.getX(); ty[i] = e.getY(); }
                jag(px, py, tx[i], ty[i], 9, true);
                px = tx[i]; py = ty[i];
            }
        }

        // Membuat garis petir bergerigi (+ cabang kecil)
        void jag(double x0, double y0, double x1, double y1, double amp, boolean fork) {
            double dx = x1 - x0, dy = y1 - y0;
            double len = Math.hypot(dx, dy);
            if (len < 2) return;
            int n = Math.max(3, (int) (len / 9));
            double nx = -dy / len, ny = dx / len;
            double[] pts = new double[(n + 1) * 2];
            pts[0] = x0; pts[1] = y0;
            for (int k = 1; k < n; k++) {
                double f = k / (double) n;
                double off = (rnd.nextDouble() * 2 - 1) * amp * Math.sin(Math.PI * f);
                pts[k * 2] = x0 + dx * f + nx * off;
                pts[k * 2 + 1] = y0 + dy * f + ny * off;
            }
            pts[n * 2] = x1; pts[n * 2 + 1] = y1;
            paths.add(pts);
            if (fork && n >= 4 && rnd.nextDouble() < 0.7) {
                int k = 1 + rnd.nextInt(n - 2);
                double a = Math.atan2(dy, dx) + (rnd.nextBoolean() ? 1 : -1) * (0.5 + rnd.nextDouble() * 0.7);
                double l = 12 + rnd.nextDouble() * 16;
                double fx = pts[k * 2], fy = pts[k * 2 + 1];
                paths.add(new double[]{fx, fy,
                        fx + Math.cos(a) * l * 0.5 + (rnd.nextDouble() - 0.5) * 5,
                        fy + Math.sin(a) * l * 0.5 + (rnd.nextDouble() - 0.5) * 5,
                        fx + Math.cos(a) * l, fy + Math.sin(a) * l});
            }
        }

        boolean update(double dt) {
            t += dt;
            regen += dt;
            if (regen >= 0.045) { regen = 0; rebuild(); }
            return t < LIFE;
        }

        void render(Graphics2D g) {
            double fade = Math.pow(1 - t / LIFE, 0.6);
            fade *= 0.8 + 0.2 * Math.sin(clock * 70);
            for (int i = 0; i < tx.length; i++) {
                Gfx.glow(g, tx[i], ty[i], 20, TESLA_COLOR, 0.55 * fade);
            }
            Gfx.glow(g, ox, oy, 16, TESLA_COLOR, 0.7 * fade);

            float[] widths = {8f, 3.6f, 1.5f};
            Color[] cols = {Gfx.alpha(TESLA_COLOR, 0.25 * fade),
                    Gfx.alpha(new Color(205, 160, 255), 0.85 * fade),
                    Gfx.alpha(Color.WHITE, fade)};
            for (int pass = 0; pass < 3; pass++) {
                g.setStroke(new BasicStroke(widths[pass],
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(cols[pass]);
                for (double[] pts : paths) {
                    Path2D.Double path = new Path2D.Double();
                    path.moveTo(pts[0], pts[1]);
                    for (int k = 2; k + 1 < pts.length; k += 2) {
                        path.lineTo(pts[k], pts[k + 1]);
                    }
                    g.draw(path);
                }
            }
        }
    }

    // ---- RocketLauncher: roket + ledakan ----
    private class Rocket extends Effect {
        double x, y, ang, speed = 150, life = 0, smokeAcc = 0, tx, ty;
        final Enemy target; final double radius;
        Rocket(double x, double y, double ang, Enemy target, double radius) {
            this.x = x; this.y = y; this.ang = ang;
            this.target = target; this.radius = radius;
            this.tx = target.getX(); this.ty = target.getY();
        }
        boolean update(double dt) {
            life += dt;
            tx = target.getX();
            ty = target.getY();
            double d = Math.hypot(tx - x, ty - y);
            double desired = Math.atan2(ty - y, tx - x);
            if (d < 70) {
                ang = desired; // dekat target: langsung kunci
            } else {
                double maxTurn = 7 * dt;
                ang += Gfx.clamp(Gfx.normalizeAngle(desired - ang), -maxTurn, maxTurn);
            }
            speed = Math.min(560, speed + 950 * dt);
            double step = speed * dt;
            if (d <= step + 5 || life > 2.5) {
                effects.add(new Explosion(tx, ty, radius, true));
                return false;
            }
            x += Math.cos(ang) * step;
            y += Math.sin(ang) * step;

            smokeAcc += dt;
            while (smokeAcc > 0.018) {
                smokeAcc -= 0.018;
                double bx = x - Math.cos(ang) * 10, by = y - Math.sin(ang) * 10;
                particle(bx, by, (rnd.nextDouble() - 0.5) * 18, (rnd.nextDouble() - 0.5) * 18,
                        0.55, 3.5, 9, new Color(140, 140, 146), 1.2, 0, 0, true, false);
                if (rnd.nextDouble() < 0.5) {
                    particle(bx, by, -Math.cos(ang) * 40, -Math.sin(ang) * 40,
                            0.18, 3, 0.5, new Color(255, 190, 80), 3, 0, 0, false, false);
                }
            }
            return true;
        }
        void render(Graphics2D g) {
            Graphics2D h = (Graphics2D) g.create();
            h.translate(x, y);
            h.rotate(ang);
            double flick = 0.5 + 0.5 * Math.sin(clock * 55);
            Gfx.glow(h, -9, 0, 15, ROCKET_COLOR, 0.55);
            // api
            h.setColor(new Color(255, 120, 30, 220));
            h.fill(Gfx.poly(-8, -2.4, -16 - flick * 6, 0, -8, 2.4));
            h.setColor(new Color(255, 235, 150));
            h.fill(Gfx.poly(-8, -1.3, -12 - flick * 3, 0, -8, 1.3));
            // sirip
            h.setColor(new Color(150, 45, 45));
            h.fill(Gfx.poly(-9, 0, -12, -6.5, -4, 0, -12, 6.5));
            // badan
            h.setPaint(new GradientPaint(0, -3, new Color(235, 240, 245), 0, 3, new Color(140, 150, 165)));
            h.fill(new java.awt.geom.RoundRectangle2D.Double(-9, -2.8, 15, 5.6, 3, 3));
            // hidung
            h.setColor(new Color(230, 60, 50));
            h.fill(Gfx.poly(5, -2.8, 12, 0, 5, 2.8));
            h.dispose();
        }
    }

    private class Explosion extends Effect {
        final double x, y, radius; final boolean big;
        final double life; double t = 0;
        Explosion(double x, double y, double radius, boolean big) {
            this.x = x; this.y = y; this.radius = radius; this.big = big;
            this.life = big ? 0.95 : 0.65;
            int debris = big ? 24 : 12;
            for (int i = 0; i < debris; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                double s = 70 + rnd.nextDouble() * (big ? 260 : 170);
                particle(x, y, Math.cos(a) * s, Math.sin(a) * s,
                        0.35 + rnd.nextDouble() * 0.45, 3.2, 0.8,
                        rnd.nextBoolean() ? new Color(255, 200, 70) : new Color(255, 120, 40),
                        3.0, 120, 0, false, true);
            }
            int smoke = big ? 10 : 4;
            for (int i = 0; i < smoke; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                double s = 15 + rnd.nextDouble() * 45;
                particle(x, y, Math.cos(a) * s, Math.sin(a) * s - 12,
                        0.8 + rnd.nextDouble() * 0.5, 6, radius * 0.38 + 6,
                        new Color(85, 85, 92), 1.6, -8, 0, true, false);
            }
        }
        boolean update(double dt) { t += dt; return t < life; }
        void render(Graphics2D g) {
            // bekas hangus
            if (big) {
                double sk = Gfx.clamp01(1 - t / life);
                g.setColor(new Color(10, 10, 14, (int) (95 * sk)));
                double r = radius * 0.5;
                g.fill(new Ellipse2D.Double(x - r, y - r * 0.8, r * 2, r * 1.6));
            }
            // bola api
            double p1 = Gfx.clamp01(t / 0.35);
            double ease = 1 - (1 - p1) * (1 - p1);
            double fa = 1 - Gfx.clamp01((t - 0.12) / 0.5);
            double fr = radius * 0.78 * ease;
            if (fa > 0 && fr > 2) {
                Gfx.radial(g, x, y, fr, new float[]{0f, 0.4f, 0.75f, 1f},
                        new Color[]{Gfx.alpha(new Color(255, 250, 215), fa),
                                Gfx.alpha(new Color(255, 175, 45), fa * 0.9),
                                Gfx.alpha(new Color(210, 65, 20), fa * 0.55),
                                Gfx.alpha(new Color(120, 30, 10), 0)});
            }
            // kilat putih
            if (t < 0.09) {
                Gfx.glow(g, x, y, radius * 0.95, Color.WHITE, 0.9 * (1 - t / 0.09));
            }
            // gelombang kejut: mencapai radius splash sebenarnya
            double p2 = Gfx.clamp01(t / 0.45);
            double ringR = radius * (1 - Math.pow(1 - p2, 3));
            double ra = Math.pow(1 - p2, 1.1);
            if (ringR > 2 && ra > 0.01) {
                g.setColor(Gfx.alpha(new Color(255, 150, 60), 0.12 * ra));
                g.fill(new Ellipse2D.Double(x - ringR, y - ringR, ringR * 2, ringR * 2));
                g.setStroke(new BasicStroke((float) (1.5 + 4.5 * (1 - p2))));
                g.setColor(Gfx.alpha(new Color(255, 205, 120), 0.9 * ra));
                g.draw(new Ellipse2D.Double(x - ringR, y - ringR, ringR * 2, ringR * 2));
            }
        }
    }

    // ---- IceTower: proyektil es + pembekuan ----
    private class IceShard extends Effect {
        double x, y, ang = 0, tx, ty, life = 0, spin = 0;
        final Enemy target;
        IceShard(double x, double y, Enemy target) {
            this.x = x; this.y = y; this.target = target;
            this.tx = target.getX(); this.ty = target.getY();
            this.ang = Math.atan2(ty - y, tx - x);
        }
        boolean update(double dt) {
            life += dt;
            spin += dt * 14;
            tx = target.getX();
            ty = target.getY();
            double ex = tx - x, ey = ty - y;
            double d = Math.hypot(ex, ey);
            double step = 500 * dt;
            if (d <= step + 5 || life > 1.5) {
                effects.add(new FrostBurst(tx, ty));
                return false;
            }
            ang = Math.atan2(ey, ex);
            x += Math.cos(ang) * step;
            y += Math.sin(ang) * step;
            if (rnd.nextDouble() < 0.75) {
                particle(x, y, (rnd.nextDouble() - 0.5) * 36, (rnd.nextDouble() - 0.5) * 36,
                        0.4, 3, 0.6, new Color(205, 245, 255), 2, 20, 0, false, false);
            }
            return true;
        }
        void render(Graphics2D g) {
            Graphics2D h = (Graphics2D) g.create();
            h.translate(x, y);
            h.rotate(ang);
            Gfx.glow(h, 0, 0, 14, ICE_COLOR, 0.5);
            h.setPaint(new GradientPaint(-9, 0, new Color(120, 220, 250, 230),
                    11, 0, new Color(255, 255, 255, 255)));
            h.fill(Gfx.poly(-10, 0, -2, -3.8, 12, 0, -2, 3.8));
            h.setColor(new Color(225, 250, 255, 220));
            h.setStroke(new BasicStroke(1f));
            h.draw(Gfx.poly(-10, 0, -2, -3.8, 12, 0, -2, 3.8));
            // serpihan kecil yang berputar
            AffineTransform keep = h.getTransform();
            h.rotate(spin);
            h.setColor(new Color(215, 248, 255, 190));
            h.fill(Gfx.poly(-8, 0, -11, -2.2, -14, 0, -11, 2.2));
            h.setTransform(keep);
            h.dispose();
        }
    }

    private class FrostBurst extends Effect {
        static final double LIFE = 0.75;
        final double x, y; double t = 0;
        FrostBurst(double x, double y) {
            this.x = x; this.y = y;
            for (int i = 0; i < 14; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                double s = 40 + rnd.nextDouble() * 110;
                particle(x, y, Math.cos(a) * s, Math.sin(a) * s,
                        0.35 + rnd.nextDouble() * 0.35, 2.6, 0.8,
                        rnd.nextBoolean() ? new Color(235, 252, 255) : new Color(130, 225, 255),
                        3.2, 30, 0, false, true);
            }
        }
        boolean update(double dt) { t += dt; return t < LIFE; }
        void render(Graphics2D g) {
            double k = t / LIFE;
            double fade = 1 - k;
            double e = 1 - Math.pow(1 - Gfx.clamp01(t / 0.3), 3);

            // genangan es di tanah
            double pr = 26 * e;
            g.setColor(Gfx.alpha(new Color(170, 235, 255), 0.22 * fade));
            g.fill(new Ellipse2D.Double(x - pr, y - pr * 0.8, pr * 2, pr * 1.6));
            // kilat awal
            if (t < 0.16) {
                Gfx.glow(g, x, y, 22, new Color(220, 250, 255), 0.85 * (1 - t / 0.16));
            }
            // cincin es
            double rr = 34 * e;
            g.setStroke(new BasicStroke((float) (1 + 2.5 * fade)));
            g.setColor(Gfx.alpha(ICE_COLOR, 0.85 * fade));
            g.draw(new Ellipse2D.Double(x - rr, y - rr, rr * 2, rr * 2));
            // duri es
            Graphics2D h = (Graphics2D) g.create();
            h.translate(x, y);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4 + 0.39;
                double len = (i % 2 == 0 ? 26 : 17) * e;
                double inner = 5;
                double px = -Math.sin(a) * 2.6, py = Math.cos(a) * 2.6;
                Path2D.Double spike = Gfx.poly(
                        Math.cos(a) * inner + px, Math.sin(a) * inner + py,
                        Math.cos(a) * (inner + len), Math.sin(a) * (inner + len),
                        Math.cos(a) * inner - px, Math.sin(a) * inner - py);
                h.setColor(Gfx.alpha(new Color(215, 248, 255), 0.85 * fade));
                h.fill(spike);
                h.setStroke(new BasicStroke(0.8f));
                h.setColor(Gfx.alpha(ICE_COLOR, 0.9 * fade));
                h.draw(spike);
            }
            h.dispose();
        }
    }
}
