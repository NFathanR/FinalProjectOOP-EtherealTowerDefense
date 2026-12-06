package com.etherealtowerdefense.game.entities.enemyType.common;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.entities.enemyType.elite.FreddyFazbear;
import java.util.List;

public class Freddle extends Enemy {
    public static final float BASE_HP = 200f;
    public static final float BASE_SPEED = 160f;
    public static final int BASE_DAMAGE = 33;
    public static final float EXPLOSION_RADIUS = FreddyFazbear.SECONDARY_HITBOX_RADIUS;
    public static final float EXPLOSION_STUN_DURATION = 3f;

    private float activationDelay;

    public Freddle(Texture texture, List<Vector2> path) {
        super(texture, path, BASE_SPEED, BASE_HP, BASE_DAMAGE, 1);
        renderWidth = renderHeight = 48f;
    }

    public void setActivationDelay(float delay) {
        activationDelay = Math.max(0f, delay);
    }

    @Override
    public void resetForReuse() {
        activationDelay = 0f;
        super.resetForReuse();
    }

    @Override
    public void update(float delta) {
        if (activationDelay > 0f) {
            float waitingTime = Math.min(activationDelay, delta);
            activationDelay -= waitingTime;
            delta -= waitingTime;
            if (activationDelay > 0f) return;
        }
        super.update(delta);
    }

    @Override
    public float damage(float amount) {
        return isTargetable() ? super.damage(amount) : 0f;
    }

    @Override
    public boolean isTargetable() {
        return isActive() && activationDelay <= 0f;
    }

    public void stunNearbyTowers(List<Tower> towers) {
        for (Tower tower : towers) {
            if (getPosition().dst(tower.getPosition()) <= EXPLOSION_RADIUS) {
                tower.stunFor(EXPLOSION_STUN_DURATION);
            }
        }
    }
}
