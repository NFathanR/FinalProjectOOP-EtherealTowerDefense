package com.etherealtowerdefense.game.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.etherealtowerdefense.game.audio.SoundManager;

public class Enemy {
    protected final Vector2 position = new Vector2();
    private final Vector2 lastMovementDirection = new Vector2();
    private final Vector2 knockbackVelocity = new Vector2();
    protected List<Vector2> path;
    protected int waypoint;
    protected float speed, health, maxHealth, distanceTravelled, rotation, turningSpeed;
    protected boolean active;
    protected Texture texture;
    protected float renderWidth = 44f;
    protected float renderHeight = 44f;
    protected int baseDamage = 1;
    protected int dennyReward = 1;
    private int shieldLayers;
    private float shieldHealth;
    private float maxShieldHealth;
    private float initialSpeed;
    private float initialMaxHealth;
    private float burnTimer, burnTickTimer, burnDamage;
    private float slowTimer, freezeTimer, stunTimer;
    private float originalSpeed;
    private final Color renderTint = new Color(Color.WHITE);

    protected float hitFlashTimer;
    protected float shakeTimer;

    protected float shakeX;
    protected float shakeY;

    private static final float FLASH_DURATION = 0.12f;
    private static final float SHAKE_DURATION = 0.18f;
    private static final float SHAKE_INTENSITY = 3f;
    private static final Color FIRE_TINT = new Color(1f, 0.48f, 0.08f, 1f);
    private static final Color SLOW_TINT = new Color(0.06f, 0.1f, 0.34f, 1f);
    private static final Color FREEZE_TINT = new Color(0.48f, 0.78f, 1f, 1f);
    private static final Color STUN_TINT = new Color(0.34f, 0.27f, 0.4f, 1f);
    private static final Color DAMAGE_TINT = new Color(1f, 0.2f, 0.2f, 1f);

    protected SoundManager soundManager;

    public Enemy(Texture texture, List<Vector2> path, float speed, float health) {
        this(texture, path, speed, health, 1, 1);
    }

    public Enemy(Texture texture, List<Vector2> path, float speed, float health, int baseDamage, int dennyReward) {
        this.baseDamage = baseDamage;
        this.dennyReward = dennyReward;
        this.initialSpeed = speed;
        this.initialMaxHealth = health;
        init(texture, path, speed, health);
    }

    public void init(Texture texture, List<Vector2> path, float speed, float health) {
        this.initialSpeed = speed;
        this.initialMaxHealth = health;
        this.texture = texture;
        this.path = path;
        this.speed = speed;
        this.health = this.maxHealth = health;
        this.waypoint = 1;
        this.distanceTravelled = 0f;
        this.active = true;
        this.rotation = 0f;
        this.turningSpeed = speed * 3f;
        position.set(path.get(0));
        lastMovementDirection.setZero();
        knockbackVelocity.setZero();
        if (path != null && path.size() > 1) {
            lastMovementDirection.set(path.get(1)).sub(path.get(0)).nor();
        }
        this.hitFlashTimer = 0f;
        shieldLayers = 0;
        shieldHealth = 0f;
        maxShieldHealth = 0f;
        burnTimer = burnTickTimer = burnDamage = slowTimer = freezeTimer = stunTimer = 0f;
        this.shakeTimer = 0f;
        this.shakeX = 0f;
        this.shakeY = 0f;

        this.waypoint = 0;
        this.rotation = 0f;

        if (this.path != null && !this.path.isEmpty()) {
            Vector2 direction = new Vector2(this.path.get(0))
                .sub(this.position).nor();

            this.rotation = (direction.angleDeg() + 90f) % 360f;
        }
    }

    public void initAt(Texture texture, List<Vector2> path, Vector2 start, float speed, float health) {
        init(texture, path, speed, health);
        position.set(start);
    }

    public void update(float delta) {
        if (!active || path == null) return;
        this.hitFlashTimer = Math.max(0f, this.hitFlashTimer - delta);
        this.shakeTimer = Math.max(0f, this.shakeTimer - delta);
        if (burnTimer > 0f) {
            burnTimer = Math.max(0f, burnTimer - delta);
            burnTickTimer -= delta;
            while (burnTickTimer <= 0f && burnTimer > 0f && active) {
                damage(burnDamage);
                burnTickTimer += 0.5f;
            }
        }
        slowTimer = Math.max(0f, slowTimer - delta);
        freezeTimer = Math.max(0f, freezeTimer - delta);
        stunTimer = Math.max(0f, stunTimer - delta);
        float remaining = (stunTimer > 0f || freezeTimer > 0f
            ? 0f
            : speed * (slowTimer > 0f ? 0.5f : 1f)) * delta;

        if (this.shakeTimer > 0f) {
            float progress = this.shakeTimer / SHAKE_DURATION;
            float intensity = SHAKE_INTENSITY * progress;

            float elapsed = SHAKE_DURATION - this.shakeTimer;

            this.shakeX = MathUtils.sin(elapsed * 70f) * intensity;
            this.shakeY = MathUtils.cos(elapsed * 85f) * intensity;
        } else {
            this.shakeX = 0f;
            this.shakeY = 0f;
        }
        if (waypoint < path.size()) {
            Vector2 target = path.get(waypoint);
            Vector2 direction = new Vector2(target).sub(position).nor();
            if (!direction.isZero(0.0001f)) lastMovementDirection.set(direction);

            float targetRotation = (direction.angleDeg() + 90f) % 360f;

            float difference = (targetRotation - rotation + 540f) % 360f - 180f;

            float maxTurn = turningSpeed * delta;

            if (Math.abs(difference) <= maxTurn) {
                rotation = targetRotation;
            } else {
                rotation += Math.signum(difference) * maxTurn;
            }

            rotation = (rotation + 360f) % 360f;
        }
        while (remaining > 0 && waypoint < path.size()) {
            Vector2 target = path.get(waypoint);
            float distance = position.dst(target);
            if (distance <= remaining) {
                position.set(target);
                distanceTravelled += distance;
                remaining -= distance;
                waypoint++;
            } else {
                Vector2 direction = new Vector2(target).sub(position).nor();
                if (!direction.isZero(0.0001f)) lastMovementDirection.set(direction);

                position.mulAdd(direction, remaining);
                distanceTravelled += remaining;
                remaining = 0;
            }
        }
        // Apply external knockback after path movement so it is not cancelled
        // by the path-following step in the same frame.
        if (!knockbackVelocity.isZero(0.01f)) {
            position.mulAdd(knockbackVelocity, delta);
            knockbackVelocity.scl(Math.max(0f, 1f - 6f * delta));
        }

        if (waypoint >= path.size()) active = false;
    }

    public void draw(SpriteBatch batch) {
        if (!active) return;

        Color previousColor = batch.getColor().cpy();
        renderTint.set(Color.WHITE);
        if (freezeTimer > 0f) renderTint.lerp(FREEZE_TINT, 0.7f);
        else if (stunTimer > 0f) renderTint.lerp(STUN_TINT, 0.5f);
        else if (slowTimer > 0f) renderTint.lerp(SLOW_TINT, 0.5f);
        else if (burnTimer > 0f) renderTint.lerp(FIRE_TINT, 0.5f);
        if (hitFlashTimer > 0f) {
            renderTint.lerp(DAMAGE_TINT, Math.min(1f, hitFlashTimer / FLASH_DURATION));
        }
        batch.setColor(renderTint);

        batch.draw(
            texture,
            position.x + shakeX - renderWidth / 2f,
            position.y + shakeY - renderHeight / 2f,
            renderWidth / 2f,
            renderHeight / 2f,
            renderWidth,
            renderHeight,
            1f,
            1f,
            rotation,
            0,
            0,
            texture.getWidth(),
            texture.getHeight(),
            false,
            false
        );

        batch.setColor(previousColor);
    }

    public void drawEffect(ShapeRenderer shapes) {
        if (!active || shieldHealth <= 0f) return;
        shapes.setColor(0.25f, 0.85f, 1f, 0.78f);
        shapes.circle(position.x, position.y, Math.max(renderWidth, renderHeight) * 0.58f, 36);
    }

    public void applyTowerEffects(List<Tower> towers) { }

    public float damage(float amount) {
        if (!active || amount <= 0f) return 0f;
        amount *= getStunDamageMultiplier();
        if (shieldHealth > 0f) {
            shieldHealth = Math.max(0f, shieldHealth - amount);
            shieldLayers = (int)Math.ceil(shieldHealth / getShieldHealthPerLayer());
            hitFlashTimer = FLASH_DURATION;
            shakeTimer = SHAKE_DURATION;
            if (soundManager != null) soundManager.playEnemyHitSmall();
            return 0f;
        }

        // Stunned enemies take 30% more damage from all damage sources.
        float actualDamage = Math.min(health, amount);

        health -= actualDamage;

        // sfx ketika enemy menerima damage SEN
        if (soundManager != null && actualDamage > 0f) {
            if (isBoss()) {
                soundManager.playEnemyHitBoss();
            } else {
                soundManager.playEnemyHitSmall();
            }
        }

        hitFlashTimer = FLASH_DURATION;
        shakeTimer = SHAKE_DURATION;

        if (health <= 0) {
            active = false;
        }

        return actualDamage;
    }

    public void applyBurn(float duration, float damagePerSecond) {
        if (burnTimer <= 0f) {
            burnTickTimer = 1f;
        }
        burnTimer = Math.max(burnTimer, getEffectDuration(duration));
        burnDamage = damagePerSecond;
    }
    public void applySlow(float duration) { slowTimer = Math.max(slowTimer, getEffectDuration(duration)); }
    public void applyFreeze(float duration) { freezeTimer = Math.max(freezeTimer, getEffectDuration(duration)); }
    public void applyStun(float duration) { stunTimer = Math.max(stunTimer, getEffectDuration(duration)); }
    private float getEffectDuration(float duration) { return isBoss() ? duration * 0.5f : duration; }
    protected float getStunDamageMultiplier() { return stunTimer > 0f ? 1.3f : 1f; }
    public float getBurnDuration() { return burnTimer; }
    public float getSlowDuration() { return slowTimer; }
    public float getFreezeDuration() { return freezeTimer; }
    public float getStunDuration() { return stunTimer; }
    public boolean isActive() { return active; }
    public boolean isTargetable() { return active; }
    public boolean isBoss() { return false; }
    public Vector2 getVelocity() { return new Vector2(lastMovementDirection).scl(speed); }
    public Vector2 getLastMovementDirection() { return new Vector2(lastMovementDirection); }
    public void applyKnockback(Vector2 direction, float strength) {
        if (direction == null || direction.isZero(0.0001f)) return;
        knockbackVelocity.mulAdd(direction.cpy().nor(), strength);
    }
    public Vector2 getPosition() { return position; }
    public void setPositionAndPathProgressFrom(Enemy source) {
        if (source == null) throw new IllegalArgumentException("Source enemy cannot be null");
        position.set(source.position);
        waypoint = source.waypoint;
        distanceTravelled = source.distanceTravelled;
        rotation = source.rotation;
        lastMovementDirection.set(source.lastMovementDirection);
    }
    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public float getSpeed() { return speed; }
    public int getShieldHits() { return shieldLayers; }
    public void setShieldHits(int shieldHits) {
        shieldLayers = Math.max(0, shieldHits);
        shieldHealth = shieldLayers * getShieldHealthPerLayer();
        maxShieldHealth = shieldHealth;
    }
    public float getShieldHealth() { return shieldHealth; }
    public float getMaxShieldHealth() { return maxShieldHealth; }
    private float getShieldHealthPerLayer() { return maxHealth * 0.75f + 100f; }
    public float getRenderWidth() { return renderWidth; }
    public float getRenderHeight() { return renderHeight; }
    public float getDistanceTravelled() { return distanceTravelled; }
    public void deactivate() { active = false; }
    public void dispose() { }

    /** Restores common runtime fields before this enemy is reused from EnemyPool. */
    public void resetForReuse() {
        init(texture, path, initialSpeed, initialMaxHealth);
        speed = initialSpeed;
        health = maxHealth = initialMaxHealth;
        burnTimer = burnTickTimer = burnDamage = slowTimer = freezeTimer = stunTimer = 0f;
        active = true;
    }
    public int getBaseDamage() { return baseDamage; }
    public int getDennyReward() { return dennyReward; }

    // Menerima referensi SoundManager SEN
    public void setSoundManager(SoundManager soundManager) {
        this.soundManager = soundManager;
    }
}
