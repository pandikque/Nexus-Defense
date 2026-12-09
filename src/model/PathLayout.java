package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Layout jalur musuh (ular / zig-zag) pada arena 900 x 520.
 * Satu-satunya sumber data jalur: dipakai oleh logika musuh, posisi Nexus,
 * dan penggambaran jalur di GamePanel.
 *
 * Jalur: spawn kiri-atas -> kanan -> turun -> kiri -> turun -> kanan -> turun -> kiri -> Nexus.
 */
public final class PathLayout {

    private PathLayout() {
    }

    // Titik sudut jalur (urutan dari spawn sampai Nexus)
    public static final double[][] CORNERS = {
        {0,   70},   // spawn
        {810, 70},
        {810, 185},
        {90,  185},
        {90,  300},
        {810, 300},
        {810, 415},
        {130, 415}   // Nexus
    };

    // Radius pembulatan setiap belokan (diukur pada garis tengah lane)
    public static final double CORNER_RADIUS = 40;

    // Lebar inti lane
    public static final double LANE_WIDTH = 42;

    // Jumlah segmen untuk memperhalus tiap belokan
    private static final int ARC_STEPS = 10;

    // Waypoint hasil pembulatan sudut; dipakai musuh agar belok mengikuti lengkungan
    public static final double[][] WAYPOINTS = buildWaypoints();

    private static double[][] buildWaypoints() {
        List<double[]> pts = new ArrayList<>();
        pts.add(CORNERS[0].clone());

        for (int i = 1; i < CORNERS.length - 1; i++) {
            double[] prev = CORNERS[i - 1];
            double[] c = CORNERS[i];
            double[] next = CORNERS[i + 1];

            double[] a = cornerEntry(prev, c);
            double[] b = cornerExit(c, next);

            // Kurva bezier kuadratik dengan sudut sebagai titik kontrol
            for (int s = 0; s <= ARC_STEPS; s++) {
                double t = s / (double) ARC_STEPS;
                double u = 1 - t;
                pts.add(new double[]{
                    u * u * a[0] + 2 * u * t * c[0] + t * t * b[0],
                    u * u * a[1] + 2 * u * t * c[1] + t * t * b[1]
                });
            }
        }

        pts.add(CORNERS[CORNERS.length - 1].clone());
        return pts.toArray(new double[0][]);
    }

    // Titik awal lengkungan (sebelum sudut)
    public static double[] cornerEntry(double[] prev, double[] corner) {
        return towards(corner, prev);
    }

    // Titik akhir lengkungan (sesudah sudut)
    public static double[] cornerExit(double[] corner, double[] next) {
        return towards(corner, next);
    }

    private static double[] towards(double[] from, double[] to) {
        double dx = to[0] - from[0];
        double dy = to[1] - from[1];
        double len = Math.hypot(dx, dy);
        return new double[]{from[0] + dx / len * CORNER_RADIUS,
                            from[1] + dy / len * CORNER_RADIUS};
    }

    public static double spawnX() {
        return CORNERS[0][0];
    }

    public static double spawnY() {
        return CORNERS[0][1];
    }

    public static double nexusX() {
        return CORNERS[CORNERS.length - 1][0];
    }

    public static double nexusY() {
        return CORNERS[CORNERS.length - 1][1];
    }
}
