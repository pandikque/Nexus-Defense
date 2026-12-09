package model;

public class Player {
    
    private int playerId;
    private String username;
    private int credits;
    private int score;

    //Constructopr
    public Player(int playerId,String username){
        this.playerId = playerId;
        this.username = username;
        this.credits = 500;
        this.score = 0;
    }

    //constructor dengan parameter tambahan untuk credits   
    public Player(int playerId, String username, int credits) {
        this.playerId = playerId;
        this.username = username;
        this.credits = credits;
        this.score = 0;
    }

    //nambah credit
    public void addCredits(int amount) {
        if (amount > 0) {
            credits += amount;
        }
    }

    //ngurangi credit
    public boolean spendCredits(int amount) {
        if (amount > 0 && credits >= amount ){
            credits -= amount;
            return  true;
        }

        return false;
    }

    //nambah score
    public void addScore(int points){
        if (points > 0){
            score += points;
        }
    }

    public int getPlayerId() {
        return  playerId;
    }

    public String getUsername() {
        return username;
    }

    public int getCredits(){
        return  credits;
    }

    public int getScore(){
        return score;
    }

    public void setScore(int score) {
        if (score >= 0) this.score = score;
    }
}
