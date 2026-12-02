
package model;

import java.sql.Timestamp;

// Kode disusun dengan bantuan ChatGPT sebagai pendamping pembelajaran.
public class Score {

    private int scoreId;
    private int playerId;
    private String username;
    private int score;
    private int waveReached;
    private Timestamp createdAt;

    public Score(int scoreId, int playerId, String username,
                 int score, int waveReached, Timestamp createdAt) {

        this.scoreId = scoreId;
        this.playerId = playerId;
        this.username = username;
        this.score = score;
        this.waveReached = waveReached;
        this.createdAt = createdAt;
    }

    public int getScoreId() {
        return scoreId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public int getWaveReached() {
        return waveReached;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}
