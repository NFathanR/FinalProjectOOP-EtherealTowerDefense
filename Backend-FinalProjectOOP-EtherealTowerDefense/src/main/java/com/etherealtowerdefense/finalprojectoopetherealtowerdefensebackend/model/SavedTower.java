package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class SavedTower {

    private String kind;
    private float x;
    private float y;

    protected SavedTower() { }

    public SavedTower(String kind, float x, float y) {
        this.kind = kind;
        this.x = x;
        this.y = y;
    }

    public String getKind() { return kind; }
    public float getX() { return x; }
    public float getY() { return y; }
}
