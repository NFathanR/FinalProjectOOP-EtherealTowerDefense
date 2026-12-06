package com.etherealtowerdefense.game.pools;

import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.graphics.Texture;
import com.etherealtowerdefense.game.effects.MortarField;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Projectile;
import com.etherealtowerdefense.game.entities.Tower;
import java.util.ArrayList;
import java.util.List;
import com.etherealtowerdefense.game.audio.SoundManager;

public class ProjectilePool extends Pool<Projectile> {
    private final List<Projectile> active = new ArrayList<>();
    private final SplashIndicatorManager splashIndicators;
    private final Texture fireFieldTexture;
    private final Texture iceFieldTexture;
    private final List<MortarField> fields = new ArrayList<>();
    private final SoundManager soundManager;

    public ProjectilePool(
        SplashIndicatorManager splashIndicators,
        SoundManager soundManager,
        Texture fireFieldTexture,
        Texture iceFieldTexture
    ) {
        this.splashIndicators = splashIndicators;
        this.soundManager = soundManager;
        this.fireFieldTexture = fireFieldTexture;
        this.iceFieldTexture = iceFieldTexture;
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
    protected Projectile newObject() { return new Projectile(soundManager, splashIndicators); }

    @Override
    protected void reset(Projectile projectile) {
        projectile.reset();
    }

    public void clearActiveEffects() {
        for (Projectile projectile : active) free(projectile);
        active.clear();
        fields.clear();
    }

    public void update(float delta, List<Enemy> enemies) {
        for (int i = active.size() - 1; i >= 0; i--) {
            Projectile projectile = active.get(i);
            projectile.update(delta, enemies);
            boolean mortarImpact = projectile.updateMortar(delta, enemies);
            if (mortarImpact) {
                splashIndicators.spawn(projectile.getImpactPosition(), projectile.getSplashRadius());
                Tower owner = projectile.getOwner();
                if (owner != null) {
                    Texture fieldTexture = "fire".equals(owner.getUpgradedElement())
                        ? fireFieldTexture
                        : "ice".equals(owner.getUpgradedElement()) ? iceFieldTexture : null;
                    if (fieldTexture != null) {
                        fields.add(new MortarField(
                            projectile.getImpactPosition(),
                            projectile.getSplashRadius(),
                            owner,
                            fieldTexture
                        ));
                    }
                }
                soundManager.playMortarHit();
            }
            if (!projectile.isActive()) {
                active.remove(i);
                free(projectile);
            }
        }
        for (int i = fields.size() - 1; i >= 0; i--) {
            MortarField field = fields.get(i);
            field.update(delta, enemies);
            if (field.isExpired()) fields.remove(i);
        }
    }

    public void drawMortarFields(SpriteBatch batch) {
        for (MortarField field : fields) field.draw(batch);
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
