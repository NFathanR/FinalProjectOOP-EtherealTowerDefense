package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "high_scores", uniqueConstraints = @UniqueConstraint(columnNames = "user_id"))
public class HighScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private GameUser user;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int wave;

    @Column(nullable = false)
    private Instant achievedAt = now();

    protected HighScore() { }

    public HighScore(GameUser user, int score, int wave) {
        this.user = user;
        this.score = score;
        this.wave = wave;
    }

    public void update(int score, int wave) {
        this.score = score;
        this.wave = wave;
        this.achievedAt = now();
    }

    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public Long getId() { return id; }
    public GameUser getUser() { return user; }
    public int getScore() { return score; }
    public int getWave() { return wave; }
    public Instant getAchievedAt() { return achievedAt; }
}
