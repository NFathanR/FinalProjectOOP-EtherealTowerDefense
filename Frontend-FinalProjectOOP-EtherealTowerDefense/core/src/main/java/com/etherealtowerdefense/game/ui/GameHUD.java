package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.entities.Enemy;

import java.util.ArrayList;
import java.util.List;

public class GameHUD implements Disposable {
    public static class TowerOption {
        public final String id;
        public final String name;
        public final int cost;

        public TowerOption(String id, String name, int cost) {
            this.id = id;
            this.name = name;
            this.cost = cost;
        }

        // Kept for compatibility with any other existing HUD construction.
        public TowerOption(String id, String name) {
            this(id, name, 0);
        }
    }

    /** Dipanggil saat pemain memilih tower (id) atau membatalkan pilihan (null). */
    public interface TowerSelectListener {
        void onTowerSelected(String towerId);
    }

    private static final float RACK_HEIGHT = 180f;
    private static final float START_BUTTON_WIDTH = 220f;
    private static final float START_BUTTON_HEIGHT = 42f;
    private static final float TOP_MARGIN = 12f;

    private final Stage stage;
    private final List<Table> dennyPopups = new ArrayList<>();
    private final Vector2 mousePosition = new Vector2();
    private final HoverOpacityTransition baseBarOpacity = new HoverOpacityTransition();
    private final HoverOpacityTransition dennyCounterOpacity = new HoverOpacityTransition();
    private final float worldMinY;
    private final BitmapFont font;
    private final Texture whiteTexture;
    private final TextureRegionDrawable white;
    private final List<Texture> extraTextures = new ArrayList<>();

    // Image-based gameplay health bars.
    private final Texture bottomBarTexture;
    private final Texture baseHpEmptyTexture;
    private final Texture baseHpFullTexture;
    private final Texture dennyCounterTexture;
    private final BitmapFont dennyCounterFont;
    private final DennyCounterActor dennyCounterActor;
    private final BottomBarUI bottomBarUI;
    private final HealthBarsActor healthBarsActor;
    private static final float BASE_SKEW = 15f;
    private final BossBarUI bossBarUI;

    private final Texture dennyTexture;
    private final TextureRegionDrawable denny;
    private final Label.LabelStyle dennyStyle;
    private final Label dennyLabel;
    private final List<TowerOption> options;
    private final TowerCardUI towerCardUI;
    private final TowerSelectListener listener;
    private final TowerSidebar towerSidebar;
    private String selectedId;
    private int dennyAmount;

    public GameHUD(Viewport viewport, List<TowerOption> options,
                   TowerSelectListener listener, TowerSidebar.ActionsListener sidebarListener) {
        this.worldMinY = -RACK_HEIGHT;
        this.options = new ArrayList<>(options);
        this.listener = listener;
        stage = new Stage(viewport);

        // Texture 1x1 putih untuk menggambar bar dan background tanpa file gambar.
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whiteTexture = new Texture(pixmap);
        pixmap.dispose();
        white = new TextureRegionDrawable(new TextureRegion(whiteTexture));

        font = FontFactory.create(22f);
        dennyTexture = new Texture(Gdx.files.internal("icons/icon_denny.png"));
        dennyTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        denny = new TextureRegionDrawable(new TextureRegion(dennyTexture));
        dennyStyle = new Label.LabelStyle(font, Color.WHITE);
        dennyLabel = new Label("0", dennyStyle);
        dennyCounterTexture = loadHudTexture("ui/gameplay/denny_counter.png");
        dennyCounterFont = FontFactory.create(24f);

        bottomBarTexture = loadHudTexture("ui/gameplay/bottom_bar.png");
        baseHpEmptyTexture = loadHudTexture("ui/healthbars/base/base_healthbar_empty.png");
        baseHpFullTexture = loadHudTexture("ui/healthbars/base/base_healthbar_full.png");

        // The old text-button tower rack is replaced by the dynamic image-card rack.
        Table top = new Table();
        top.add().left().top();
        top.add().expandX();
        top.add().right().top();

        Table topArea = new Table();
        topArea.add(top).growX().pad(12f).row();
        topArea.add().grow();

        Table root = new Table();
        root.setBounds(
            0f,
            worldMinY,
            viewport.getWorldWidth(),
            viewport.getWorldHeight()
        );

        root.add(topArea).width(1280f).growY();
        root.add().width(320f).growY();
        root.row();

        stage.addActor(new BottomBarBackgroundActor());
        stage.addActor(root);

        healthBarsActor = new HealthBarsActor();
        bottomBarUI = new BottomBarUI(worldMinY, viewport.getWorldWidth());
        stage.addActor(bottomBarUI);
        towerCardUI = new TowerCardUI(this.options, id -> select(id),
            worldMinY, viewport.getWorldWidth(), viewport.getWorldHeight());
        stage.addActor(towerCardUI);
        dennyCounterActor = new DennyCounterActor();
        stage.addActor(dennyCounterActor);
        stage.addActor(healthBarsActor);
        bossBarUI = new BossBarUI();
        stage.addActor(bossBarUI);

        towerSidebar = new TowerSidebar(sidebarListener);
        stage.addActor(towerSidebar);
        onBaseHpChanged(1, 1);
        updateCamera();
    }

    private Texture loadHudTexture(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        extraTextures.add(texture);
        return texture;
    }

    public void updateBossHealthBars(List<Enemy> enemies, com.badlogic.gdx.math.Vector2 basePosition) {
        if (bossBarUI != null) bossBarUI.setBosses(enemies, basePosition);
    }

    public void onBaseHpChanged(int current, int max) {
        int safeMax = Math.max(max, 1);
        int safeCurrent = Math.max(0, Math.min(current, safeMax));
        float percent = safeCurrent / (float) safeMax;
        if (healthBarsActor != null) healthBarsActor.baseFraction = percent;
    }

    public void onDennyChanged(int amount) {
        dennyAmount = Math.max(0, amount);
        dennyLabel.setText(String.valueOf(dennyAmount));
        towerCardUI.setDennyAmount(dennyAmount);
    }

    public void showDennyPopup(float worldX, float worldY, int amount) {
        Table popup = new Table();
        popup.setTouchable(Touchable.disabled);
        popup.add(new Image(denny)).size(20f);
        popup.add(new Label("+" + amount, dennyStyle)).padLeft(4f);
        popup.pack();
        popup.setPosition(worldX - popup.getWidth()/2f, worldY);
        dennyPopups.add(popup);
        popup.addAction(Actions.sequence(
            Actions.parallel(
                Actions.moveBy(0f, 48f, .9f, Interpolation.pow2Out),
                Actions.sequence(Actions.delay(.4f), Actions.fadeOut(.5f))
            ),
            Actions.run(() -> dennyPopups.remove(popup)),
            Actions.removeActor()
        ));
        stage.addActor(popup);
    }

    public void clearTransientPopups() {
        for (Table popup : new ArrayList<>(dennyPopups)) {
            popup.clearActions();
            popup.remove();
        }
        dennyPopups.clear();
    }

    public void setSelectedTower(String id) {
        selectedId = id;
        towerCardUI.setSelectedTower(id);
    }

    /** Briefly fades the selected card into its insufficient-funds appearance. */
    public void shakeTowerSelector(String id) {
        towerCardUI.flashInsufficient(id);
    }

    public void clearSelection() {
        setSelectedTower(null);
        towerSidebar.hide();
    }
    public void showTowerSidebar(Tower tower) { towerSidebar.show(tower); }
    public String getSelectedTowerId() { return selectedId; }

    /** Connects the bottom-bar play button to the game's wave-start action. */
    public void setWaveControls(Runnable startWave) {
        bottomBarUI.setPlayAction(startWave);
    }

    public void setBottomBarListener(BottomBarUI.Listener listener) {
        bottomBarUI.setListener(listener);
    }

    public void updateBottomBar(boolean waveActive, int wave) {
        bottomBarUI.setWaveStatus(waveActive, wave);
    }

    public boolean isAutoplayEnabled() {
        return bottomBarUI.isAutoplayEnabled();
    }

    public float getSpeedMultiplier() {
        return bottomBarUI.getSpeedMultiplier();
    }

    public void togglePauseFromKeyboard() {
        bottomBarUI.togglePauseFromKeyboard();
    }

    public void resetPlaybackControls() {
        bottomBarUI.resetControls();
    }

    public void toggleAutoplayFromKeyboard() {
        bottomBarUI.toggleAutoplayFromKeyboard();
    }

    public void toggleSpeedFromKeyboard() {
        bottomBarUI.toggleSpeedFromKeyboard();
    }

    public boolean handleTowerSidebarShortcut(int keycode) {
        return towerSidebar.handleKeyboardShortcut(keycode);
    }

    public void bopPlayButtonFromKeyboard() {
        bottomBarUI.bopPlayButtonFromKeyboard();
    }

    public Stage getStage() { return stage; }
    public void render(float delta) { stage.getViewport().apply(); stage.act(delta); stage.draw(); }

    private boolean isMouseNear(float x, float y, float width, float height, float padding) {
        mousePosition.set(Gdx.input.getX(), Gdx.input.getY());
        stage.getViewport().unproject(mousePosition);
        return mousePosition.x >= x - padding && mousePosition.x <= x + width + padding
            && mousePosition.y >= y - padding && mousePosition.y <= y + height + padding;
    }

    public void resize(int width, int height) {
        // centerCamera=false: kalau true, kamera di-reset ke (w/2, h/2) sehingga seluruh HUD
        // (HP, Start Wave, Denny, rack tower) bergeser turun sebesar RACK_HEIGHT.
        stage.getViewport().update(width, height, false);
        updateCamera();
    }
    private void updateCamera() {
        Viewport viewport = stage.getViewport();

        viewport.getCamera().position.set(
            viewport.getWorldWidth() / 2f,
            worldMinY + viewport.getWorldHeight() / 2f,
            0f
        );

        viewport.getCamera().update();
    }

    @Override public void dispose() {
        stage.dispose();
        bossBarUI.dispose();
        bottomBarUI.dispose();
        towerCardUI.dispose();
        dennyCounterFont.dispose();
        whiteTexture.dispose();
        dennyTexture.dispose();
        for (Texture texture : extraTextures) texture.dispose();
        towerSidebar.dispose();
    }

    private final class BottomBarBackgroundActor extends Actor {
        private BottomBarBackgroundActor() {
            setTouchable(Touchable.disabled);
            setBounds(0f, worldMinY, stage.getViewport().getWorldWidth(), 187f);
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            batch.setColor(Color.WHITE);
            batch.draw(bottomBarTexture, getX(), getY(), 1600f, 187f);
        }
    }

    private final class DennyCounterActor extends Actor {
        private DennyCounterActor() {
            setTouchable(Touchable.disabled);
            setBounds(0f, worldMinY, stage.getViewport().getWorldWidth(),
                stage.getViewport().getWorldHeight());
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            float top = worldMinY + stage.getViewport().getWorldHeight();
            float counterX = 38f;
            float counterY = top - 174f;
            float opacity = dennyCounterOpacity.update(
                isMouseNear(counterX, counterY, 226f, 62f, 16f), Gdx.graphics.getDeltaTime());
            batch.setColor(1f, 1f, 1f, opacity);
            batch.draw(dennyCounterTexture, counterX, counterY, 226f, 62f);
            batch.setColor(Color.WHITE);

            String value = String.valueOf(dennyAmount);
            int digits = Math.max(8, value.length());
            String padded = value;
            while (padded.length() < digits) padded = "0" + padded;

            float scale = Math.min(1f, 8f / (float) digits);
            dennyCounterFont.getData().setScale(scale);
            float availableLeft = counterX + 60f;
            float availableWidth = 145f;
            GlyphLayout layout = new GlyphLayout();
            layout.setText(dennyCounterFont, padded);
            float totalWidth = layout.width;
            float drawX = availableLeft + (availableWidth - totalWidth) / 2f;
            float baseline = counterY + (60f - dennyCounterFont.getCapHeight()) / 2f + 20f;
            int leadingZeros = digits - value.length();
            String grey = padded.substring(0, leadingZeros);
            String whiteDigits = padded.substring(leadingZeros);

            dennyCounterFont.setColor(Color.GRAY.r, Color.GRAY.g, Color.GRAY.b, opacity);
            dennyCounterFont.draw(batch, grey, drawX, baseline);
            GlyphLayout greyLayout = new GlyphLayout();
            greyLayout.setText(dennyCounterFont, grey);
            drawX += greyLayout.width;
            dennyCounterFont.setColor(1f, 1f, 1f, opacity);
            dennyCounterFont.draw(batch, whiteDigits, drawX, baseline);
            dennyCounterFont.setColor(Color.WHITE);
            dennyCounterFont.getData().setScale(1f);
        }
    }

    private final class HealthBarsActor extends Actor {
        private float baseFraction = 1f;
        private static final float BASE_X = 48f;
        private static final float BASE_WIDTH = 494f;
        private static final float BASE_HEIGHT = 54f;

        HealthBarsActor() {
            setTouchable(Touchable.disabled);
            setBounds(0f, worldMinY, stage.getViewport().getWorldWidth(),
                stage.getViewport().getWorldHeight());
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            float top = worldMinY + stage.getViewport().getWorldHeight();
            float baseY = top - BASE_HEIGHT - 24f;
            float opacity = baseBarOpacity.update(
                isMouseNear(BASE_X, baseY, BASE_WIDTH, BASE_HEIGHT, 16f), Gdx.graphics.getDeltaTime());
            // Empty frame is always drawn, including at 100% HP.
            batch.setColor(1f, 1f, 1f, opacity);
            batch.draw(baseHpEmptyTexture, BASE_X, baseY, BASE_WIDTH, BASE_HEIGHT);
            batch.setColor(Color.WHITE);
            drawCroppedFill(batch, baseHpFullTexture, BASE_X, baseY,
                BASE_WIDTH, BASE_HEIGHT, 60f, 488f, 7f, 31f,
                baseFraction, true, BASE_SKEW, opacity);
        }

        private void drawCroppedFill(Batch batch, Texture texture,
                                     float x, float y, float width, float height,
                                     float leftPx, float rightPx, float topPx, float bottomPx,
                                     float fraction, boolean fillFromLeft, float skew, float opacity) {

            fraction = Math.max(0f, Math.min(1f, fraction));
            if (fraction <= 0f) return;

            float sourceWidth = rightPx - leftPx;
            float visibleWidth = sourceWidth * fraction;

            float bottom = y;
            float top = y + height;

            float left = x + leftPx;
            float right = left + visibleWidth;

            // Fixed-angle clipping boundary.
            float clipBottom;
            float clipTop;

            if (fillFromLeft) {
                clipBottom = right - skew;
                clipTop = right + skew;
            } else {
                clipBottom = left - skew;
                clipTop = left + skew;
            }

            // No diagonal clipping at full health.
            if (fraction >= 0.999f) {
                clipBottom = right;
                clipTop = right;
            }

            float uLeft = leftPx / texture.getWidth();
            float uRight = (leftPx + visibleWidth) / texture.getWidth();

            float uClipBottom = (clipBottom - x) / texture.getWidth();
            float uClipTop = (clipTop - x) / texture.getWidth();

            float color = Color.toFloatBits(1f, 1f, 1f, opacity);

            float[] vertices;

            if (fillFromLeft) {
                vertices = new float[] {
                    left, bottom, color, uLeft, 1f,
                    clipBottom, bottom, color, uClipBottom, 1f,
                    clipTop, top, color, uClipTop, 0f,
                    left, top, color, uLeft, 0f
                };
            } else {
                vertices = new float[] {
                    clipBottom, bottom, color, uClipBottom, 1f,
                    right, bottom, color, uRight, 1f,
                    right, top, color, uRight, 0f,
                    clipTop, top, color, uClipTop, 0f
                };
            }

            batch.draw(texture, vertices, 0, vertices.length);
        }
    }

    private void select(String id) {
        setSelectedTower(id);
        if (listener != null) listener.onTowerSelected(id);
    }
    private Drawable bordered(Color fill, Color border) {
        Pixmap pixmap = new Pixmap(12,12,Pixmap.Format.RGBA8888);
        pixmap.setColor(border); pixmap.fill();
        pixmap.setColor(fill); pixmap.fillRectangle(4,4,4,4);
        Texture texture = new Texture(pixmap); pixmap.dispose();
        extraTextures.add(texture);
        return new com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable(
            new com.badlogic.gdx.graphics.g2d.NinePatch(texture,4,4,4,4));
    }
}
