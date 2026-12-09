package util;

import java.io.Serializable;

public class SavedTower implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String type;
    private final double x;
    private final double y;

    public SavedTower(String type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }
    public String getType() { return type; }
    public double getX() { return x; }
    public double getY() { return y; }
}
