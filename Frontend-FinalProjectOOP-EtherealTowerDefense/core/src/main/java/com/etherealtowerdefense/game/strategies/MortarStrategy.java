package com.etherealtowerdefense.game.strategies;

import com.badlogic.gdx.graphics.Texture;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.pools.ProjectilePool;
import com.etherealtowerdefense.game.audio.SoundManager;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Configurable fixed-destination splash attack used by the Mortar tower. */
public class MortarStrategy implements AttackStrategy {

    private final ProjectilePool pool;
    private final Texture projectile;
    private final Map<String, Texture> projectileVariants;
    private float fireInterval;
    private float damage;
    private String element = "physical";
    private final float projectileTravelSpeed;
    private final float splashRadius;
    private final float deadzoneRadius;
    private final SoundManager soundManager; // SFX
    private final List<Timer.Task> pendingShots = new ArrayList<>();

    public MortarStrategy(ProjectilePool pool, Texture projectile, SoundManager soundManager) {
        this(pool, projectile, Collections.emptyMap(), 5f, 55f, 300f, 75f, 130f, soundManager);
    }

    public MortarStrategy(
        ProjectilePool pool,
        Texture projectile,
        Map<String, Texture> projectileVariants,
        SoundManager soundManager
    ) {
        this(pool, projectile, projectileVariants, 5f, 55f, 300f, 75f, 130f, soundManager);
    }

    public MortarStrategy(
        ProjectilePool pool,
        Texture projectile,
        Map<String, Texture> projectileVariants,
        float fireInterval,
        float damage,
        float projectileTravelSpeed,
        float splashRadius,
        float deadzoneRadius,
        SoundManager soundManager
    ) {
        this.pool = pool;
        this.projectile = projectile;
        this.projectileVariants = new HashMap<>(projectileVariants);
        this.fireInterval = fireInterval;
        this.damage = damage;
        this.projectileTravelSpeed = projectileTravelSpeed;
        this.splashRadius = splashRadius;
        this.deadzoneRadius = deadzoneRadius;
        this.soundManager = soundManager;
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
        this(
            pool,
            projectile,
            Collections.emptyMap(),
            fireInterval,
            damage,
            projectileTravelSpeed,
            splashRadius,
            deadzoneRadius,
            soundManager
        );
    }

    @Override
    public void fire(Tower tower, Enemy target) {
        boolean electric = "electric".equals(tower.getUpgradedElement());
        int shots = electric ? 3 : 1;

        for (int i = 0; i < shots; i++) {
            final int shotIndex = i;

            Timer.Task task = new Timer.Task() {
                @Override
                public void run() {
                    if (!pendingShots.remove(this)) return;
                    if (!isValidTarget(tower, target)) return;

                    // Capture the enemy's CURRENT position when this shell fires.
                    Vector2 destination = new Vector2(target.getPosition());
                    Texture selectedProjectile = projectileVariants.getOrDefault(
                        tower.getUpgradedElement(),
                        projectile
                    );

                    pool.obtainMortar(
                        selectedProjectile,
                        tower.getPosition(),
                        destination,
                        damage,
                        splashRadius,
                        projectileTravelSpeed,
                        tower
                    );

                    soundManager.playMortarShoot();
                }
            };
            pendingShots.add(task);
            Timer.schedule(task, shotIndex * 0.5f);
        }
    }

    @Override
    public void cancelPendingAttacks() {
        for (Timer.Task task : pendingShots) {
            task.cancel();
        }
        pendingShots.clear();
    }

    private boolean isValidTarget(Tower tower, Enemy target) {
        return target != null
            && target.isTargetable()
            && tower.getPosition().dst(target.getPosition()) <= tower.getRange()
            && canTarget(tower, target);
    }

    public void upgrade(String element) {
        this.element = element;
        if ("electric".equals(element)) {
            damage *= 0.5f;
        }

        if ("ether".equals(element)) {
            fireInterval += 1f;
        }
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
        int shots = "electric".equals(element) ? 3 : 1;
        return damage * shots / fireInterval;
    }

    @Override
    public float getFireInterval() {
        return fireInterval;
    }

    @Override
    public List<UpgradeStat> getUpgradeStats(String element) {
        float upgradedDamage = damage * ("electric".equals(element) ? 0.5f : 1f);
        float upgradedInterval = fireInterval + ("ether".equals(element) ? 1f : 0f);
        int upgradedShots = "electric".equals(element) ? 3 : 1;
        List<UpgradeStat> stats = new ArrayList<>();
        AttackStrategy.addUpgradeStat(stats, "DMG", getDamage(), upgradedDamage, "");
        AttackStrategy.addUpgradeStat(stats, "DPS", getDps(), upgradedDamage * upgradedShots / upgradedInterval, "");
        AttackStrategy.addUpgradeStat(stats, "ATK Speed", getFireInterval(), upgradedInterval, "s");
        return stats;
    }

    @Override
    public List<SidebarDetail> getSidebarDetails() {
        List<SidebarDetail> details = new ArrayList<>();
        details.add(AttackStrategy.detail("Splash", AttackStrategy.formatTiles(splashRadius)));
        addElementDetails(details, element);
        return details;
    }

    @Override
    public List<SidebarDetail> getUpgradeDetails(String element) {
        List<SidebarDetail> details = new ArrayList<>();
        if ("electric".equals(element)) {
            details.add(AttackStrategy.detail("Burst-fire", "3 shots"));
        }
        addElementDetails(details, element, false);
        return details;
    }

    private void addElementDetails(List<SidebarDetail> details, String element) {
        addElementDetails(details, element, true);
    }

    private void addElementDetails(List<SidebarDetail> details, String element, boolean includeBurstFire) {
        if ("fire".equals(element)) {
            details.add(AttackStrategy.detail("Fire Field", "7s"));
            details.add(AttackStrategy.detail("Burn", "7s"));
        } else if ("ice".equals(element)) {
            details.add(AttackStrategy.detail("Ice Field", "7s"));
            details.add(AttackStrategy.detail("Slow", "7s"));
        } else if ("electric".equals(element) && includeBurstFire) {
            details.add(AttackStrategy.detail("Burst-fire", "3 shots"));
        } else if ("ether".equals(element)) {
            details.add(AttackStrategy.detail("Stun", "2s"));
        }
    }
}
