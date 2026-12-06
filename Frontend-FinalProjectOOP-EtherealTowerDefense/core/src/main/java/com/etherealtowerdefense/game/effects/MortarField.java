package com.etherealtowerdefense.game.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MortarField {
    private static final float DURATION = 7f;
    private static final float GROW_DURATION = 0.3f;
    private static final float INITIAL_SCALE = 0.12f;

    private final Vector2 center = new Vector2();
    private final float radius;
    private final Tower owner;
    private final Texture texture;
    private final Set<Enemy> affected = new HashSet<>();
    private float elapsed;

    public MortarField(Vector2 center, float radius, Tower owner, Texture texture) {
        this.center.set(center);
        this.radius = radius;
        this.owner = owner;
        this.texture = texture;
    }

    public void update(float delta, List<Enemy> enemies) {
        elapsed = Math.min(DURATION, elapsed + delta);
        if (isExpired()) return;

        for (Enemy enemy : enemies) {
            if (enemy.isActive()
                && enemy.getPosition().dst(center) <= radius
                && affected.add(enemy)) {
                owner.applyElementEffect(enemy);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        if (isExpired()) return;

        float growth = MathUtils.clamp(elapsed / GROW_DURATION, 0f, 1f);
        growth = 1f - (1f - growth) * (1f - growth);
        float size = radius * 2f * MathUtils.lerp(INITIAL_SCALE, 1f, growth);
        float alpha = 1f - MathUtils.clamp(elapsed / DURATION, 0f, 1f);
        Color previousColor = batch.getColor().cpy();
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(texture, center.x - size / 2f, center.y - size / 2f, size, size);
        batch.setColor(previousColor);
    }

    public boolean isExpired() {
        return elapsed >= DURATION;
    }
}
