package com.etherealtowerdefense.game.strategies;

import com.badlogic.gdx.graphics.Texture;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.pools.ProjectilePool;
import com.etherealtowerdefense.game.audio.SoundManager;

/** Configurable homing-projectile attack used by the Cannon tower. */
public class CannonStrategy implements AttackStrategy {

    private final ProjectilePool pool;
    private final Texture projectile;
    private float fireInterval;
    private float damage;
    private final float projectileSpeed;
    private final SoundManager soundManager; // SFX

    public CannonStrategy(ProjectilePool pool, Texture projectile, SoundManager soundManager) {
        this(pool, projectile, 0.8f, 25f, 430f, soundManager);
    }

    public CannonStrategy(
        ProjectilePool pool,
        Texture projectile,
        float fireInterval,
        float damage,
        float projectileSpeed,
        SoundManager soundManager
    ) {
        this.pool = pool;
        this.projectile = projectile;
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.projectileSpeed = projectileSpeed;
        this.soundManager = soundManager;
    }

    @Override
    public void fire(Tower tower, Enemy target) {
        tower.triggerRecoil();
        pool.obtain(projectile, tower.getPosition(), target, projectileSpeed, damage, tower);
        soundManager.playCannonShoot(); //sfx
    }

    public void upgrade(String element) {
        if ("fire".equals(element)) damage += 15f;
        if ("electric".equals(element)) fireInterval = .5f;
    }

    @Override
    public Float getDamage() { return damage; }

    @Override
    public float getFireInterval() {
        return fireInterval;
    }
}
