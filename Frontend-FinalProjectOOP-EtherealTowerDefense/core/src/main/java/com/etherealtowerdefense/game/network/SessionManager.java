package com.etherealtowerdefense.game.network;

public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private String token;
    private String username;
    private int personalBestWave;
    private int personalBestScore;
    private long personalRank;

    private SessionManager() { }

    public static SessionManager get() {
        return INSTANCE;
    }

    public boolean isLoggedIn() {
        return token != null && !token.isBlank();
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public int getPersonalBestWave() {
        return personalBestWave;
    }

    public int getPersonalBestScore() {
        return personalBestScore;
    }

    public long getPersonalRank() {
        return personalRank;
    }

    public void setSession(String token, String username) {
        this.token = token;
        this.username = username;
    }

    public void updatePersonalBest(int bestScore, int bestWave, long rank) {
        this.personalBestScore = bestScore;
        this.personalBestWave = bestWave;
        this.personalRank = rank;
    }

    public void clear() {
        token = null;
        username = null;
        personalBestWave = 0;
        personalBestScore = 0;
        personalRank = 0;
    }
}
