package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.math.Interpolation;

final class HoverOpacityTransition {
    private static final float DURATION = 0.3f;
    private static final float HOVER_OPACITY = 0.3f;

    private float opacity = 1f;
    private float startOpacity = 1f;
    private float targetOpacity = 1f;
    private float elapsed = DURATION;

    float update(boolean hovered, float delta) {
        float nextTarget = hovered ? HOVER_OPACITY : 1f;
        if (nextTarget != targetOpacity) {
            startOpacity = opacity;
            targetOpacity = nextTarget;
            elapsed = 0f;
        }

        if (elapsed < DURATION) {
            elapsed = Math.min(DURATION, elapsed + delta);
            float progress = Interpolation.smooth.apply(elapsed / DURATION);
            opacity = startOpacity + (targetOpacity - startOpacity) * progress;
        }
        return opacity;
    }
}
