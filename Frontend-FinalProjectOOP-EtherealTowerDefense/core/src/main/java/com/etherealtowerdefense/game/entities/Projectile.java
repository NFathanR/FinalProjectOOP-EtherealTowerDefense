package com.etherealtowerdefense.game.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;
import com.etherealtowerdefense.game.audio.SoundManager;
import com.etherealtowerdefense.game.strategies.CannonStrategy;
import com.etherealtowerdefense.game.strategies.CannonRotorStrategy;

public class Projectile {
    private static final float ETHER_CANNON_SPLASH_RADIUS = 48f;

    private final Vector2 position = new Vector2();
    private final Vector2 destination = new Vector2();
    private Enemy target;
    private Texture texture;
    private float speed, damage, splashRadius, travelDuration, progress;
    private float baseSize = 90f, lobScale = 1f, rotation;
    private float startX, startY;
    private boolean active, lobbed;
    private Tower owner;
    private final SoundManager soundManager;
    private final SplashIndicatorManager splashIndicators;


    public Projectile(SoundManager soundManager, SplashIndicatorManager splashIndicators) {
        this.soundManager = soundManager;
        this.splashIndicators = splashIndicators;
    }

    public void init(Texture texture, Vector2 start, Enemy target, float speed, float damage, Tower owner) {
        this.texture = texture;
        position.set(start);
        this.target = target;
        this.speed = speed;
        this.damage = damage;
        splashRadius = 0f;
        progress = 0f;
        lobbed = false;
        rotation = 0f;
        active = true;
        this.owner = owner;
    }

    public void initMortar(Texture texture, Vector2 start, Vector2 impactPoint,
                           float damage, float splashRadius, float travelSpeed, Tower owner) {
        this.texture = texture;
        position.set(start);
        startX = start.x;
        startY = start.y;
        destination.set(impactPoint);
        target = null;
        this.damage = damage;
        this.splashRadius = splashRadius;
        float distance = start.dst(impactPoint);
        travelDuration = Math.max(0.18f, distance / travelSpeed);
        // Short shots have a deliberately smaller apparent arc, avoiding a huge shell on close targets.
        lobScale = Math.min(1f, distance / 260f);
        progress = 0f;
        rotation = 0f;
        lobbed = true;
        active = true;
        this.owner = owner;
    }

    public void update(float delta, List<Enemy> enemies) {
        if (!active || lobbed) return;
        if (target == null || !target.isActive()) { active = false; return; }
        Vector2 direction = new Vector2(target.getPosition()).sub(position);
        if (!direction.isZero()) {
            // rotor_bullet.png points downward in its unrotated artwork (270 degrees).
            rotation = direction.angleDeg() - 270f;
        }
        float step = speed * delta;
        if (direction.len() <= step + 10f) {
            boolean rotorEther = owner != null
                && "Cannon Rotor".equals(owner.getDisplayName())
                && "ether".equals(owner.getUpgradedElement());
            if (rotorEther) owner.applyElementEffect(target);
            float dealt = target.damage(damage);

            // SFX jika serangan menghasilkan damage SEN
            if (dealt > 0f) {
                playHitSound();
            }

            if (owner != null) {
                owner.addLifetimeDamage(dealt);
                if (!rotorEther) owner.applyElementEffect(target);
                if ("ether".equals(owner.getUpgradedElement())
                    && "Cannon".equals(owner.getDisplayName())) {
                    splashIndicators.spawn(target.getPosition(), ETHER_CANNON_SPLASH_RADIUS);
                    for (Enemy enemy : enemies) {
                        if (enemy != target && enemy.isActive()
                            && enemy.getPosition().dst(target.getPosition()) <= ETHER_CANNON_SPLASH_RADIUS) {
                            float splashDamage = enemy.damage(damage * .25f);
                            owner.addLifetimeDamage(splashDamage);
                        }
                    }
                }
            }
            active = false;
        } else position.mulAdd(direction.nor(), step);
    }

    // Menentukan SFX berdasarkan jenis tower SEN
    private void playHitSound() {
        if (owner == null) return;

        if (owner.getStrategy() instanceof CannonStrategy) {
            soundManager.playCannonHit();
        } else if (owner.getStrategy() instanceof CannonRotorStrategy) {
            soundManager.playRotorHit();
        }
    }

    public boolean updateMortar(float delta, List<Enemy> enemies) {
        if (!active || !lobbed) return false;
        float averageFactor = 1f - 0.65f * (2f / (float)Math.PI);
        float speedFactor = 1f - 0.65f * (float)Math.sin(Math.PI * progress);
        progress = Math.min(1f, progress + (delta / travelDuration) * speedFactor / averageFactor);
        position.set(startX + (destination.x - startX) * progress,
                     startY + (destination.y - startY) * progress);
        if (progress >= 1f) {
            for (Enemy enemy : enemies) {
                if (enemy.isActive() && enemy.getPosition().dst(destination) <= splashRadius) {
                    float dealt = enemy.damage(damage);

                    if (owner != null) {
                        owner.addLifetimeDamage(dealt);
                        owner.applyElementEffect(enemy);
                    }
                }
            }
            active = false;
            return true;
        }
        return false;
    }

    public void draw(SpriteBatch batch) {
        if (!active) return;
        float size = baseSize;
        if (lobbed) size *= 1f + 1.35f * lobScale * (float)Math.sin(Math.PI * progress);
        batch.draw(
            new TextureRegion(texture),
            position.x - size / 2f,
            position.y - size / 2f,
            size / 2f,
            size / 2f,
            size,
            size,
            1f,
            1f,
            rotation
        );
    }

    public Tower getOwner() { return owner; }
    public boolean isLobbed() {
        return lobbed;
    }
    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
    public void reset() {
        active = false;
        target = null;
        owner = null;
        texture = null;
        splashRadius = 0f;
        travelDuration = 0f;
        progress = 0f;
        lobbed = false;
    }
    public Vector2 getImpactPosition() { return destination; }
    public float getSplashRadius() { return splashRadius; }
    public void setMortarStart(Vector2 start) { startX = start.x; startY = start.y; }
}
