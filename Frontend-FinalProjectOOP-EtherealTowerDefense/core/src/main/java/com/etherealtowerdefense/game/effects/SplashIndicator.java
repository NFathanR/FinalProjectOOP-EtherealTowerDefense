package com.etherealtowerdefense.game.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

/** A stationary, fading circle for a splash-damage attack. */
public class SplashIndicator {

    private static final float DEFAULT_DURATION = 1f;
    private static final Color DEFAULT_INDICATOR_COLOR = new Color(1f, 0.58f, 0.12f, 1f);

    private final Vector2 position = new Vector2();
    private final Color indicatorColor = new Color();
    private final float radius;
    private final float duration;
    private float elapsed;

    public SplashIndicator(Vector2 position, float radius) {
        this(position, radius, DEFAULT_INDICATOR_COLOR, DEFAULT_DURATION);
    }

    public SplashIndicator(Vector2 position, float radius, Color indicatorColor) {
        this(position, radius, indicatorColor, DEFAULT_DURATION);
    }

    public SplashIndicator(Vector2 position, float radius, float duration) {
        this(position, radius, DEFAULT_INDICATOR_COLOR, duration);
    }

    public SplashIndicator(Vector2 position, float radius, Color indicatorColor, float duration) {
        this.position.set(position);
        this.radius = radius;
        this.indicatorColor.set(indicatorColor);
        this.duration = Math.max(0.01f, duration);
    }

    public void update(float delta) {
        elapsed += delta;
    }

    public void draw(ShapeRenderer shapes) {
        float alpha = Math.max(0f, 1f - elapsed / duration);
        shapes.setColor(indicatorColor.r, indicatorColor.g, indicatorColor.b, alpha);
        shapes.circle(position.x, position.y, radius, 48);
    }

    public boolean isExpired() {
        return elapsed >= duration;
    }
}
