package com.etherealtowerdefense.game.strategies;

import com.badlogic.gdx.graphics.Texture;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.pools.ProjectilePool;
import com.etherealtowerdefense.game.audio.SoundManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Configurable homing-projectile attack used by the Cannon tower. */
public class CannonStrategy implements AttackStrategy {

    private final ProjectilePool pool;
    private final Texture projectile;
    private final Map<String, Texture> projectileVariants;
    private float fireInterval;
    private float damage;
    private final float projectileSpeed;
    private final SoundManager soundManager; // SFX
    private String element = "physical";

    public CannonStrategy(ProjectilePool pool, Texture projectile, SoundManager soundManager) {
        this(pool, projectile, Collections.emptyMap(), 0.8f, 25f, 430f, soundManager);
    }

    public CannonStrategy(
        ProjectilePool pool,
        Texture projectile,
        Map<String, Texture> projectileVariants,
        SoundManager soundManager
    ) {
        this(pool, projectile, projectileVariants, 0.8f, 25f, 430f, soundManager);
    }

    public CannonStrategy(
        ProjectilePool pool,
        Texture projectile,
        Map<String, Texture> projectileVariants,
        float fireInterval,
        float damage,
        float projectileSpeed,
        SoundManager soundManager
    ) {
        this.pool = pool;
        this.projectile = projectile;
        this.projectileVariants = new HashMap<>(projectileVariants);
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.projectileSpeed = projectileSpeed;
        this.soundManager = soundManager;
    }

    public CannonStrategy(
        ProjectilePool pool,
        Texture projectile,
        float fireInterval,
        float damage,
        float projectileSpeed,
        SoundManager soundManager
    ) {
        this(pool, projectile, Collections.emptyMap(), fireInterval, damage, projectileSpeed, soundManager);
    }

    @Override
    public void fire(Tower tower, Enemy target) {
        tower.triggerRecoil();
        Texture selectedProjectile = projectileVariants.getOrDefault(
            tower.getUpgradedElement(),
            projectile
        );
        pool.obtain(selectedProjectile, tower.getPosition(), target, projectileSpeed, damage, tower);
        soundManager.playCannonShoot(); //sfx
    }

    public void upgrade(String element) {
        this.element = element;
        if ("fire".equals(element)) damage += 15f;
        if ("electric".equals(element)) damage += 10f;
        if ("electric".equals(element)) fireInterval = .5f;
    }

    @Override
    public List<UpgradeStat> getUpgradeStats(String element) {
        float upgradedDamage = damage
            + ("fire".equals(element) ? 15f : "electric".equals(element) ? 10f : 0f);
        float upgradedInterval = "electric".equals(element) ? .5f : fireInterval;
        List<UpgradeStat> stats = new ArrayList<>();
        AttackStrategy.addUpgradeStat(stats, "DMG", getDamage(), upgradedDamage, "");
        AttackStrategy.addUpgradeStat(stats, "DPS", getDps(), upgradedDamage / upgradedInterval, "");
        AttackStrategy.addUpgradeStat(stats, "ATK Speed", getFireInterval(), upgradedInterval, "s");
        return stats;
    }

    @Override
    public List<SidebarDetail> getSidebarDetails() {
        List<SidebarDetail> details = new ArrayList<>();
        addElementEffect(details, element);
        if ("ether".equals(element)) {
            details.add(AttackStrategy.detail("Splash", AttackStrategy.formatTiles(48f)));
        }
        return details;
    }

    @Override
    public List<SidebarDetail> getUpgradeDetails(String element) {
        List<SidebarDetail> details = new ArrayList<>();
        addElementEffect(details, element);
        if ("ether".equals(element)) {
            details.add(AttackStrategy.comparison(
                "Splash",
                "—",
                AttackStrategy.formatTiles(48f)
            ));
        }
        return details;
    }

    private void addElementEffect(List<SidebarDetail> details, String element) {
        if ("fire".equals(element)) details.add(AttackStrategy.detail("Burn", "7s"));
        if ("ice".equals(element)) details.add(AttackStrategy.detail("Slow", "7s"));
    }

    @Override
    public Float getDamage() { return damage; }

    @Override
    public float getFireInterval() {
        return fireInterval;
    }
}
