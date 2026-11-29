package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "game_saves", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "slot"}))
public class GameSave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private GameUser user;

    @Column(nullable = false)
    private int slot;

    private int wave;
    private int baseHp;
    private int maxBaseHp;
    private int denny;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "game_save_towers", joinColumns = @JoinColumn(name = "save_id"))
    private List<SavedTower> towers = new ArrayList<>();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected GameSave() { }

    public GameSave(GameUser user, int slot) {
        this.user = user;
        this.slot = slot;
    }

    public void update(int wave, int baseHp, int maxBaseHp, int denny, List<SavedTower> newTowers) {
        this.wave = wave;
        this.baseHp = baseHp;
        this.maxBaseHp = maxBaseHp;
        this.denny = denny;
        this.towers.clear();
        this.towers.addAll(newTowers);
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public GameUser getUser() { return user; }
    public int getSlot() { return slot; }
    public int getWave() { return wave; }
    public int getBaseHp() { return baseHp; }
    public int getMaxBaseHp() { return maxBaseHp; }
    public int getDenny() { return denny; }
    public List<SavedTower> getTowers() { return towers; }
    public Instant getUpdatedAt() { return updatedAt; }
}
