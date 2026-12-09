package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

// Helper kecil untuk menggambar efek Java2D (glow, warna transparan, polygon).
final class Gfx {

    private Gfx() { }

    static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }

    static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // Normalisasi sudut ke rentang [-PI, PI]
    static double normalizeAngle(double a) {
        while (a > Math.PI) a -= Math.PI * 2;
        while (a < -Math.PI) a += Math.PI * 2;
        return a;
    }

    // Warna dengan alpha 0..1
    static Color alpha(Color c, double a) {
        int v = (int) Math.round(clamp01(a) * 255);
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), v);
    }

    static Color lerp(Color a, Color b, double t) {
        t = clamp01(t);
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    // Cahaya radial lembut: terang di tengah, transparan di tepi
    static void glow(Graphics2D g, double x, double y, double r, Color c, double a) {
        if (r < 1 || a <= 0) return;
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(x, y), (float) r,
                new float[]{0f, 1f},
                new Color[]{alpha(c, a), alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }

    // Gradient radial dengan banyak titik warna
    static void radial(Graphics2D g, double x, double y, double r,
                       float[] fractions, Color[] colors) {
        if (r < 1) return;
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(x, y), (float) r, fractions, colors));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }

    // Polygon tertutup dari pasangan koordinat x,y,x,y,...
    static Path2D.Double poly(double... xy) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i + 1 < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        p.closePath();
        return p;
    }

    // Polygon beraturan dengan n sisi
    static Path2D.Double regular(int n, double radius, double startAngle) {
        double[] pts = new double[n * 2];
        for (int i = 0; i < n; i++) {
            double a = startAngle + i * Math.PI * 2 / n;
            pts[i * 2] = Math.cos(a) * radius;
            pts[i * 2 + 1] = Math.sin(a) * radius;
        }
        return poly(pts);
    }
}
