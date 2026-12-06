
package com.etherealtowerdefense.game.strategies;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.etherealtowerdefense.game.audio.SoundManager;

public class CaesarShieldStrategy implements AttackStrategy {

    private enum Phase { IDLE, WINDUP, SPIN }

    private final SplashIndicatorManager splashIndicators;
    private final float fireInterval;
    private float damage;
    private final float splashRadius;
    private final float windupDuration;
    private final float windupAngle;
    private final float spinDuration;
    private final float totalSpinDegrees;
    private float knockbackStrength;
    private String element = "physical";
    private int swingCount;
    private int electricTick = -1;

    private final float normalScale = 1f;
    private final float maxScale = 1.25f;
    private final float growDuration = 0.15f;

    private final Set<Enemy> hitThisAttack = new HashSet<>();
    private final Vector2 knockbackDirection = new Vector2();

    private Phase phase = Phase.IDLE;
    private Enemy target;
    private float cooldown;
    private float phaseElapsed;
    private float spinDirection = -1f;
    private float windupStartRotation;
    private float spinStartRotation;

    private final SoundManager soundManager;

    public CaesarShieldStrategy(SplashIndicatorManager splashIndicators, SoundManager soundManager) {
        this(splashIndicators, 1.8f, 35f, 95f, 0.35f, 30f, 1f, 1440f, 260f, soundManager);
    }

    public CaesarShieldStrategy(
        SplashIndicatorManager splashIndicators,
        float fireInterval,
        float damage,
        float splashRadius,
        float windupDuration,
        float windupAngle,
        float spinDuration,
        float totalSpinDegrees,
        float knockbackStrength,
        SoundManager soundManager
    ) {
        this.splashIndicators = splashIndicators;
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.splashRadius = splashRadius;
        this.windupDuration = windupDuration;
        this.windupAngle = windupAngle;
        this.spinDuration = spinDuration;
        this.totalSpinDegrees = totalSpinDegrees;
        this.knockbackStrength = knockbackStrength;
        this.soundManager = soundManager;
    }

    @Override
    public boolean usesCustomUpdate() {
        return true;
    }

    @Override
    public void update(Tower tower, List<Enemy> enemies, float delta) {
        cooldown = Math.max(0f, cooldown - delta);

        if (phase == Phase.IDLE) {
            tower.setVisualScale(normalScale);

            target = findTarget(tower, enemies);

            if (target != null && cooldown <= 0f) {
                beginAttack(tower, target);
            }
            return;
        }

        phaseElapsed += delta;

        if (phase == Phase.WINDUP) {
            float progress = MathUtils.clamp(
                phaseElapsed / windupDuration, 0f, 1f
            );

            float eased = progress * progress * (3f - 2f * progress);

            float windupRotation =
                windupStartRotation - spinDirection * windupAngle * eased;

            tower.setRotation(windupRotation);
            tower.setVisualScale(MathUtils.lerp(1f, 0.95f, eased));

            if (progress >= 1f) {
                phase = Phase.SPIN;
                phaseElapsed = 0f;

                spinStartRotation = windupRotation;

                splashIndicators.spawn(tower.getPosition(), splashRadius);
                hitThisAttack.clear();
                soundManager.playCaesarAttack(); //sfx serangan SEN
            }

            return;
        }

        if (phase == Phase.SPIN) {
            float progress = MathUtils.clamp(
                phaseElapsed / spinDuration, 0f, 1f
            );

            float eased = asymmetricSpinEase(progress, 0.35f);

            // Compensate for the wind-up rotation.
            float compensatedSpinDegrees = totalSpinDegrees + windupAngle;

            tower.setRotation(
                spinStartRotation + spinDirection * compensatedSpinDegrees * eased
            );

            // Rapid growth followed by gradual shrinking.
            float growProgress = growDuration / spinDuration;

            if (progress < growProgress) {
                float growth = progress / growProgress;
                float growEased = 1f - (1f - growth) * (1f - growth);

                tower.setVisualScale(
                    MathUtils.lerp(0.95f, maxScale, growEased)
                );
            } else {
                float shrinkProgress =
                    (progress - growProgress) / (1f - growProgress);

                float shrinkEased = shrinkProgress * shrinkProgress;

                tower.setVisualScale(
                    MathUtils.lerp(maxScale, normalScale, shrinkEased)
                );
            }

            if ("electric".equals(element)) {
                int tick = progress < .2f ? 0 : progress < .5f ? 1 : progress < .8f ? 2 : -1;
                if (tick >= 0 && tick != electricTick) {
                    electricTick = tick;
                    hitThisAttack.clear();
                    damageNearbyEnemies(tower, enemies);
                }
            } else if (progress <= 0.2f && electricTick < 0) {
                electricTick = 0;
                damageNearbyEnemies(tower, enemies);
            }

            if (progress >= 1f) {
                phase = Phase.IDLE;
                phaseElapsed = 0f;
                tower.setVisualScale(normalScale);
                target = null;
            }
        }
    }

    private void beginAttack(Tower tower, Enemy selectedTarget) {
        target = selectedTarget;
        swingCount++;
        electricTick = -1;
        hitThisAttack.clear();
        spinDirection = determineSpinDirection(tower, target);
        windupStartRotation = tower.getRotation();
        phaseElapsed = 0f;
        phase = Phase.WINDUP;
        cooldown = fireInterval;
        soundManager.playCaesarWindup(); //bersiap menyeranh sfxx SEN
    }

    /**
     * With LibGDX's Y-up coordinates, a target below the shield's path gives
     * a negative cross product and requires clockwise rotation.
     */
    private float determineSpinDirection(Tower tower, Enemy enemy) {
        Vector2 velocity = enemy.getVelocity();

        if (velocity.isZero(0.0001f)) {
            velocity.set(enemy.getLastMovementDirection());
        }

        Vector2 relativePosition =
            new Vector2(enemy.getPosition()).sub(tower.getPosition());

        float cross =
            velocity.x * relativePosition.y -
                velocity.y * relativePosition.x;

        if (cross < -0.0001f) return -1f;
        if (cross > 0.0001f) return 1f;

        return spinDirection;
    }

    private float asymmetricSpinEase(float progress, float accelerationShare) {
        if (progress <= accelerationShare) {
            float t = progress / accelerationShare;
            return 0.5f * t * t;
        }

        float t = (progress - accelerationShare) / (1f - accelerationShare);

        return 1f - 0.5f * (1f - t) * (1f - t);
    }

    private void damageNearbyEnemies(Tower tower, List<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (!enemy.isActive() || hitThisAttack.contains(enemy)) continue;

            if (enemy.getPosition().dst(tower.getPosition()) > splashRadius) {
                continue;
            }

            float dealt = enemy.damage(damage);
            tower.addLifetimeDamage(dealt);
            hitThisAttack.add(enemy);
            if ("fire".equals(element)) enemy.applyBurn(3f, 8f);
            if ("ice".equals(element)) enemy.applySlow(3f);
            if ("ether".equals(element) && swingCount % 3 == 0) enemy.applyStun(3f);

            // sfx ketika serangan menghasilkan damage SEN
            if (dealt > 0f) {
                soundManager.playCaesarHit();
            }

            if (!enemy.isBoss()) {
                knockbackDirection
                    .set(enemy.getVelocity())
                    .nor()
                    .scl(-1f);

                if (knockbackDirection.isZero(0.0001f)) {
                    knockbackDirection
                        .set(enemy.getLastMovementDirection())
                        .nor()
                        .scl(-1f);
                }

                enemy.applyKnockback(knockbackDirection, knockbackStrength);
            }
        }
    }

    private Enemy findTarget(Tower tower, List<Enemy> enemies) {
        Enemy best = null;
        float bestValue = 0f;
        for (Enemy enemy : enemies) {
            if (!enemy.isActive() || tower.getPosition().dst(enemy.getPosition()) > tower.getRange()) {
                continue;
            }
            float value;
            switch (tower.getTargetPriority()) {
                case LAST: value = -enemy.getDistanceTravelled(); break;
                case CLOSE: value = -tower.getPosition().dst2(enemy.getPosition()); break;
                case STRONG: value = enemy.getMaxHealth(); break;
                case FIRST:
                default: value = enemy.getDistanceTravelled(); break;
            }
            if (best == null || value > bestValue) {
                best = enemy;
                bestValue = value;
            }
        }
        return best;
    }

    public void upgrade(String element) {
        this.element = element;
        if ("electric".equals(element)) {
            damage *= .5f;
            knockbackStrength *= .5f;
        }
    }

    @Override
    public void fire(Tower tower, Enemy target) {
        // Caesar Shield starts its attack from update().
    }

    @Override
    public Float getDamage() { return damage; }
    @Override
    public Float getDps() { return damage * ("electric".equals(element) ? 3f : 1f) / fireInterval; }

    @Override
    public float getFireInterval() {
        return fireInterval;
    }
}
