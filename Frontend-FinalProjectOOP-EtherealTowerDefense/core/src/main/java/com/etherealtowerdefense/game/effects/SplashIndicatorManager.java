package com.etherealtowerdefense.game.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

/** Shared lifecycle manager for splash indicators spawned by any tower. */
public class SplashIndicatorManager {

    private final List<SplashIndicator> active = new ArrayList<>();

    public void spawn(Vector2 position, float radius) {
        active.add(new SplashIndicator(position, radius));
    }

    public void spawn(Vector2 position, float radius, Color color) {
        active.add(new SplashIndicator(position, radius, color));
    }

    public void spawn(Vector2 position, float radius, float duration) {
        active.add(new SplashIndicator(position, radius, duration));
    }

    public void update(float delta) {
        for (int i = active.size() - 1; i >= 0; i--) {
            SplashIndicator indicator = active.get(i);
            indicator.update(delta);
            if (indicator.isExpired()) active.remove(i);
        }
    }

    public void clear() {
        active.clear();
    }

    public void draw(ShapeRenderer shapes) {
        for (SplashIndicator indicator : active) indicator.draw(shapes);
    }
}
