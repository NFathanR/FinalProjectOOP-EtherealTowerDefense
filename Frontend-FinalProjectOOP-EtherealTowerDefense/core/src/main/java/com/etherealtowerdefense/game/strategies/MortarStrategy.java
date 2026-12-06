package com.etherealtowerdefense.game.strategies;

import com.badlogic.gdx.graphics.Texture;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.pools.ProjectilePool;
import com.etherealtowerdefense.game.audio.SoundManager;

/** Configurable fixed-destination splash attack used by the Mortar tower. */
public class MortarStrategy implements AttackStrategy {

    private final ProjectilePool pool;
    private final Texture projectile;
    private float fireInterval;
    private float damage;
    private final float projectileTravelSpeed;
    private final float splashRadius;
    private final float deadzoneRadius;
    private final SoundManager soundManager; // SFX

    public MortarStrategy(ProjectilePool pool, Texture projectile, SoundManager soundManager) {
        this(pool, projectile, 5f, 55f, 300f, 75f, 130f, soundManager);
    }

    public MortarStrategy(
        ProjectilePool pool,
        Texture projectile,
        float fireInterval,
        float damage,
        float projectileTravelSpeed,
        float splashRadius,
        float deadzoneRadius,
        SoundManager soundManager
    ) {
        this.pool = pool;
        this.projectile = projectile;
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.projectileTravelSpeed = projectileTravelSpeed;
        this.splashRadius = splashRadius;
        this.deadzoneRadius = deadzoneRadius;
        this.soundManager = soundManager;
    }

    @Override
    public void fire(Tower tower, Enemy target) {
        // Capture the target's position now; the shell does not track it afterward.
        int shots = "electric".equals(tower.getUpgradedElement()) ? 3 : 1;
        for (int i = 0; i < shots; i++) {
            pool.obtainMortar(
                projectile,
                tower.getPosition(),
                target.getPosition(),
                damage,
                splashRadius,
                projectileTravelSpeed,
                tower
            );
        }
    }

    public void upgrade(String element) {
        if ("electric".equals(element)) damage *= .5f;
        if ("ether".equals(element)) fireInterval += 1f;
        pool.obtainMortar(
            projectile,
            tower.getPosition(),
            target.getPosition(),
            damage,
            splashRadius,
            projectileTravelSpeed,
            tower
        );
        soundManager.playMortarShoot(); //sfx
    }

    @Override
    public boolean canTarget(Tower tower, Enemy enemy) {
        return tower.getPosition().dst(enemy.getPosition()) >= deadzoneRadius;
    }

    @Override
    public float getDeadzoneRadius() {
        return deadzoneRadius;
    }

    @Override
    public Float getDamage() { return damage; }
    @Override
    public Float getDps() {
        int shots = 1;
        // Tower's selected upgrade determines volley count in fire(); this is
        // exposed separately by the owning tower's effective-DPS calculation.
        return damage / fireInterval;
    }

    @Override
    public float getFireInterval() {
        return fireInterval;
    }
}
