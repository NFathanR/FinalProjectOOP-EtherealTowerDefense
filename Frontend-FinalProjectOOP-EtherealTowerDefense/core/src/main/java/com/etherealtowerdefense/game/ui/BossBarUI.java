package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.Glyph;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.enemyType.elite.FreddyFazbear;
import com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dynamically stacked boss health bars, sorted by boss type and proximity to the base. */
public final class BossBarUI extends Actor implements Disposable {
    private static final float WIDTH = 635f;
    private static final float HEIGHT = 60f;
    private static final float RIGHT_MARGIN = 48f;
    private static final float TOP_MARGIN = 24f;
    private static final float GAP = 8f;
    private static final int MAX_BARS = 4;
    private static final float FILL_LEFT = 63f;
    private static final float FILL_RIGHT = 523f;
    private static final float SKEW = 15f;

    private final Texture base;
    private final Texture empty;
    private final Texture full;
    private final Texture shield;
    private final Texture freddyPortrait;
    private final Texture girtablulluPortrait;
    private final BitmapFont numberFont;
    private final List<Enemy> visibleBosses = new ArrayList<>();
    private final Vector2 basePosition = new Vector2();
    private final Vector2 mousePosition = new Vector2();
    private final HoverOpacityTransition[] barOpacities = {
        new HoverOpacityTransition(),
        new HoverOpacityTransition(),
        new HoverOpacityTransition(),
        new HoverOpacityTransition()
    };
    private float screenTop;

    public BossBarUI() {
        setTouchable(Touchable.disabled);
        base = load("ui/healthbars/boss/boss_healthbar_base.png");
        empty = load("ui/healthbars/boss/boss_healthbar_empty.png");
        full = load("ui/healthbars/boss/boss_healthbar_full.png");
        shield = load("ui/healthbars/boss/boss_healthbar_shield.png");
        freddyPortrait = load("ui/healthbars/boss/boss_healthbar_image_freddy.png");
        girtablulluPortrait = load("ui/healthbars/boss/boss_healthbar_image_girtablullu.png");
        numberFont = FontFactory.create(31f);
    }

    private Texture load(String path) {
        Texture texture = new Texture(com.badlogic.gdx.Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    public void setBosses(List<Enemy> enemies, Vector2 basePosition) {
        visibleBosses.clear();
        if (basePosition != null) this.basePosition.set(basePosition);
        for (Enemy enemy : enemies) {
            if (enemy != null && enemy.isActive() && enemy.isBoss()) visibleBosses.add(enemy);
        }
        visibleBosses.sort(Comparator
            .comparingInt((Enemy e) -> e instanceof Girtablullu ? 0 : 1)
            .thenComparingDouble(e -> e.getPosition().dst2(this.basePosition)));
        if (visibleBosses.size() > MAX_BARS) {
            visibleBosses.subList(MAX_BARS, visibleBosses.size()).clear();
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float top = getStage() == null ? 0f : getStage().getViewport().getWorldHeight() - 24f;
        float minY = getStage() == null ? 0f : -180f;
        float x = getStage() == null ? 0f : getStage().getViewport().getWorldWidth() - WIDTH - RIGHT_MARGIN;
        for (int i = 0; i < visibleBosses.size(); i++) {
            Enemy boss = visibleBosses.get(i);
            float y = top - HEIGHT - i * (HEIGHT + GAP) + minY;
            Texture portrait = boss instanceof Girtablullu ? girtablulluPortrait : freddyPortrait;
            float opacity = barOpacities[i].update(
                isMouseNear(x, y, WIDTH, HEIGHT, 16f), Gdx.graphics.getDeltaTime());

            // Back-to-front: portrait, base, empty, full, shield.
            batch.setColor(1f, 1f, 1f, opacity);
            batch.draw(portrait, x, y, WIDTH, HEIGHT);
            batch.draw(base, x, y, WIDTH, HEIGHT);
            batch.draw(empty, x, y, WIDTH, HEIGHT);

            float hpFraction = boss.getMaxHealth() <= 0f ? 0f : boss.getHealth() / boss.getMaxHealth();
            // Boss HP depletes from left to right: the remaining fill stays anchored to the right.
            drawRightAnchoredFill(batch, full, x, y, hpFraction, SKEW, opacity);
            batch.setColor(Color.WHITE);

            float numberX = x + 13f;
            float numberY = y + 54f;

            if (boss instanceof Girtablullu) {
                Girtablullu girt = (Girtablullu) boss;
                if (girt.isShieldActive()) {
                    float shieldMax = boss.getMaxHealth() * Girtablullu.SHIELD_HP_RATIO;
                    float shieldFraction = shieldMax <= 0f ? 0f : girt.getShieldHp() / shieldMax;
                    drawRightAnchoredFill(batch, shield, x, y, shieldFraction, SKEW, opacity);
                }
                if (girt.isShieldActivated()) {
                    drawSkewedText(batch, String.format(java.util.Locale.ROOT, "%02d", (int)Math.ceil(girt.getShieldTimer())),
                        numberX, numberY, new Color(1f, 1f, 1f, opacity));
                } else {
                    drawSkewedText(batch, "00", numberX, numberY, new Color(.48f, .48f, .48f, opacity));
                }
            } else {
                if (boss.getMaxShieldHealth() > 0f) {
                    float shieldFraction = boss.getShieldHealth() / boss.getMaxShieldHealth();
                    drawRightAnchoredFill(batch, shield, x, y, shieldFraction, SKEW, opacity);
                }
                drawSkewedText(batch, "00", numberX, numberY, new Color(.48f, .48f, .48f, opacity));
            }
        }
        batch.setColor(Color.WHITE);
    }

    private boolean isMouseNear(float x, float y, float width, float height, float padding) {
        if (getStage() == null) return false;
        mousePosition.set(Gdx.input.getX(), Gdx.input.getY());
        getStage().getViewport().unproject(mousePosition);
        return mousePosition.x >= x - padding && mousePosition.x <= x + width + padding
            && mousePosition.y >= y - padding && mousePosition.y <= y + height + padding;
    }

    private void drawRightAnchoredFill(Batch batch, Texture texture, float x, float y,
                                       float fraction, float skew, float opacity) {
        fraction = Math.max(0f, Math.min(1f, fraction));
        if (fraction <= 0f) return;

        float bottom = y;
        float top = y + HEIGHT;
        float right = x + FILL_RIGHT;

        // The clipping edge always has the same diagonal angle.
        float clipBottom = x + FILL_RIGHT - (FILL_RIGHT - FILL_LEFT) * fraction;
        float clipTop = clipBottom + skew * 2f;
        if (fraction >= 0.999f) {
            clipTop = clipBottom;
        }

        float color = Color.toFloatBits(1f, 1f, 1f, opacity);

        float uBottom = (clipBottom - x) / texture.getWidth();
        float uTop = (clipTop - x) / texture.getWidth();
        float uRight = FILL_RIGHT / texture.getWidth();

        float[] vertices = {
            clipBottom, bottom, color, uBottom, 1f,
            right, bottom, color, uRight, 1f,
            right, top, color, uRight, 0f,
            clipTop, top, color, uTop, 0f
        };

        batch.draw(texture, vertices, 0, vertices.length);
    }

    /** Draw each glyph as a sheared quad so the digits have a consistent italic-like slant. */
    private void drawSkewedText(Batch batch, String text, float x, float baselineY, Color color) {
        numberFont.setColor(color);

        com.badlogic.gdx.graphics.g2d.GlyphLayout layout =
            new com.badlogic.gdx.graphics.g2d.GlyphLayout(numberFont, text);

        float shear = 5f;
        float startX = x;

        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));

            com.badlogic.gdx.graphics.g2d.GlyphLayout glyphLayout =
                new com.badlogic.gdx.graphics.g2d.GlyphLayout(numberFont, character);

            numberFont.draw(
                batch,
                character,
                startX + shear,
                baselineY
            );

            startX += glyphLayout.width;
        }
    }
    @Override
    public void dispose() {
        base.dispose(); empty.dispose(); full.dispose(); shield.dispose();
        freddyPortrait.dispose(); girtablulluPortrait.dispose(); numberFont.dispose();
    }
}
