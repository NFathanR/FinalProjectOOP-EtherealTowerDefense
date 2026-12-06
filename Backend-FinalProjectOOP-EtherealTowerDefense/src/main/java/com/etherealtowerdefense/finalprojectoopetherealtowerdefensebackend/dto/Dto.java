package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto;

import java.time.Instant;

public final class Dto {

    private Dto() { }

    public record RegisterRequest(String username, String password) { }

    public record LoginRequest(String username, String password) { }

    public record LoginResponse(String token, String username, Instant expiresAt) { }

    public record ScoreSubmission(int score, int wave) { }

    public record ScoreResult(boolean newBest, int bestScore, int bestWave, long rank) { }

    public record LeaderboardEntry(long rank, String username, int score, int wave, Instant achievedAt) { }
}
