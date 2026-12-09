package util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameSaveData implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int playerId;
    private final String username;
    private final int credits;
    private final int score;
    private final String difficulty;
    private final int wave;
    private final List<SavedTower> towers;

    public GameSaveData(int playerId, String username, int credits, int score,
                        String difficulty, int wave, List<SavedTower> towers) {
        this.playerId = playerId;
        this.username = username;
        this.credits = credits;
        this.score = score;
        this.difficulty = difficulty;
        this.wave = wave;
        this.towers = new ArrayList<>(towers);
    }
    public int getPlayerId() { return playerId; }
    public String getUsername() { return username; }
    public int getCredits() { return credits; }
    public int getScore() { return score; }
    public String getDifficulty() { return difficulty; }
    public int getWave() { return wave; }
    public List<SavedTower> getTowers() { return new ArrayList<>(towers); }
}
