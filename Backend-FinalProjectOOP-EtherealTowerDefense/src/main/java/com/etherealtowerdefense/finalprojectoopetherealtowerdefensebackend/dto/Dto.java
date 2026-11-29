package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto;

import java.time.Instant;
import java.util.List;

public final class Dto {

    private Dto() { }

    public record RegisterRequest(String username, String password) { }

    public record LoginRequest(String username, String password) { }

    public record LoginResponse(String token, Instant expiresAt) { }

    public record TowerData(String kind, float x, float y) { }

    public record SaveData(int wave, int baseHp, int maxBaseHp, int denny, List<TowerData> towers) { }

    public record SaveResponse(int slot, Instant updatedAt, SaveData data) { }

    public record ScoreSubmission(int score, int wave) { }

    public record ScoreResult(boolean newBest, int bestScore, int bestWave, long rank) { }

    public record LeaderboardEntry(long rank, String username, int score, int wave, Instant achievedAt) { }
}
