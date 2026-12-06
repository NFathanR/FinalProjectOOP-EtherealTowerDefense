package com.etherealtowerdefense.game.pools;

import com.badlogic.gdx.utils.Pool;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Projectile;
import java.util.ArrayList;
import java.util.List;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.audio.SoundManager;

public class ProjectilePool extends Pool<Projectile> {
    private final List<Projectile> active = new ArrayList<>();
    private final SplashIndicatorManager splashIndicators;
    private static class EffectField {
        final Vector2 center;
        final float radius;
        final Tower owner;
        final java.util.Set<Enemy> affected = new java.util.HashSet<>();
        float remaining = 7f;
        EffectField(Vector2 center, float radius, Tower owner) {
            this.center = new Vector2(center);
            this.radius = radius;
            this.owner = owner;
        }
    }
    private final List<EffectField> fields = new ArrayList<>();
    private final SoundManager soundManager;

    public ProjectilePool(SplashIndicatorManager splashIndicators, SoundManager soundManager) {
        this.splashIndicators = splashIndicators;
        this.soundManager = soundManager;
    }

    public Projectile obtain(Texture texture, Vector2 start, Enemy target,
                             float speed, float damage, Tower owner) {
        Projectile projectile = super.obtain();
        projectile.init(texture, start, target, speed, damage, owner);
        active.add(projectile);
        return projectile;
    }

    public Projectile obtainMortar(Texture texture, Vector2 start,
                                   Vector2 impactPoint, float damage,
                                   float splashRadius, float travelSpeed,
                                   Tower owner) {
        Projectile projectile = super.obtain();
        projectile.initMortar(texture, start, impactPoint, damage,
            splashRadius, travelSpeed, owner);
        projectile.setMortarStart(start);
        active.add(projectile);
        return projectile;
    }

    @Override
    protected Projectile newObject() { return new Projectile(soundManager); }

    public void update(float delta, List<Enemy> enemies) {
        for (int i = active.size() - 1; i >= 0; i--) {
            Projectile projectile = active.get(i);
            projectile.update(delta, enemies);
            boolean mortarImpact = projectile.updateMortar(delta, enemies);
            if (mortarImpact) {
                splashIndicators.spawn(projectile.getImpactPosition(), projectile.getSplashRadius());
                Tower owner = projectile.getOwner();
                if (owner != null && ("fire".equals(owner.getUpgradedElement())
                    || "ice".equals(owner.getUpgradedElement()))) {
                    fields.add(new EffectField(projectile.getImpactPosition(),
                        projectile.getSplashRadius(), owner));
                }
                soundManager.playMortarHit();
            }
            if (!projectile.isActive()) {
                active.remove(i);
                free(projectile);
            }
        }
        for (int i = fields.size() - 1; i >= 0; i--) {
            EffectField field = fields.get(i);
            field.remaining -= delta;
            for (Enemy enemy : enemies) {
                if (enemy.isActive() && enemy.getPosition().dst(field.center) <= field.radius
                    && field.affected.add(enemy)) {
                    field.owner.applyElementEffect(enemy);
                }
            }
            if (field.remaining <= 0f) fields.remove(i);
        }
    }

    public void drawCannonProjectiles(SpriteBatch batch) {
        for (Projectile projectile : active) {
            if (!projectile.isLobbed()) {
                projectile.draw(batch);
            }
        }
    }

    public void drawMortarProjectiles(SpriteBatch batch) {
        for (Projectile projectile : active) {
            if (projectile.isLobbed()) {
                projectile.draw(batch);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (Projectile projectile : active) projectile.draw(batch);
    }

}
