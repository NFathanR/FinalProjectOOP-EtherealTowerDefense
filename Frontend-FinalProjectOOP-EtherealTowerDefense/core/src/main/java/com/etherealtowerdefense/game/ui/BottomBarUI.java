package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;

/** Bottom gameplay controls and wave display. Coordinates are in the 1600x900 HUD world. */
public class BottomBarUI extends Actor implements Disposable {
    public interface Listener {
        void onPlayPressed();
        void onSpeedChanged(float speedMultiplier);
    }

    private static final float BAR_WIDTH = 1600f;
    private static final float BAR_HEIGHT = 187f;
    private static final float WAVE_X = 58f;
    private static final float WAVE_Y = 25f;
    private static final float PLAY_X = 1328f;
    private static final float PLAY_Y = 60f;
    private static final float AUTOPLAY_X = 1278f;
    private static final float SPEED_X = 1518f;
    private static final float SMALL_BUTTON_Y = 16f;
    private static final float SMALL_BUTTON_SIZE = 76f;

    private final Texture waveTexture;
    private final Texture playOnTexture;
    private final Texture playOffTexture;
    private final Texture autoplayOnTexture;
    private final Texture autoplayOffTexture;
    private final Texture speed1xTexture;
    private final Texture speed2xTexture;
    private final Texture speedPauseTexture;
    private final BitmapFont waveLabelFont;
    private final BitmapFont waveNumberFont;

    private Listener listener;
    private Runnable playAction;
    private boolean waveActive;
    private boolean autoplay;

    private int speedState = 1;
    private int lastNonPaused = 1;
    private int waveNumber;

    private static final float BOP_DURATION = 0.18f;
    private static final float BOP_STRENGTH = 0.08f;

    private float playBopTime = 0f;
    private float autoplayBopTime = 0f;
    private float speedBopTime = 0f;

    public BottomBarUI(float worldMinY, float worldWidth) {
        waveTexture = load("ui/gameplay/wave_counter.png");
        playOnTexture = load("ui/gameplay/play_on.png");
        playOffTexture = load("ui/gameplay/play_off.png");
        autoplayOnTexture = load("ui/gameplay/autoplay_on.png");
        autoplayOffTexture = load("ui/gameplay/autoplay_off.png");
        speed1xTexture = load("ui/gameplay/speed_1x.png");
        speed2xTexture = load("ui/gameplay/speed_2x.png");
        speedPauseTexture = load("ui/gameplay/speed_pause.png");
        waveLabelFont = FontFactory.create(22f);
        waveNumberFont = FontFactory.create(58f);

        setBounds(0f, worldMinY, worldWidth, 270f);
        setTouchable(Touchable.enabled);
        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button != 0) return false;

                // Check the small controls first because their visual edges overlap the play button.
                // Autoplay
                if (inside(x, y, AUTOPLAY_X, SMALL_BUTTON_Y, SMALL_BUTTON_SIZE)) {
                    toggleAutoplayFromKeyboard();
                    return true;
                }

                // Speed
                if (inside(x, y, SPEED_X, SMALL_BUTTON_Y, SMALL_BUTTON_SIZE)) {
                    toggleSpeedFromKeyboard();
                    return true;
                }

                // Play
                if (inside(x, y, PLAY_X, PLAY_Y, 203f)) {
                    if (!waveActive && playAction != null) {
                        playAction.run();
                        playBopTime = BOP_DURATION;
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private Texture load(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    private boolean inside(float x, float y, float bx, float by, float size) {
        return x >= bx && x <= bx + size && y >= by && y <= by + size;
    }

    public void setListener(Listener listener) { this.listener = listener; }
    public void setPlayAction(Runnable playAction) { this.playAction = playAction; }
    public void setWaveStatus(boolean active, int wave) {
        waveActive = active;
        waveNumber = Math.max(0, wave);
    }
    public boolean isAutoplayEnabled() { return autoplay; }
    public float getSpeedMultiplier() { return speedState == 0 ? 0f : speedState; }

    public void setAutoplay(boolean enabled) { autoplay = enabled; }

    public void toggleAutoplayFromKeyboard() {
        setAutoplay(!autoplay);
        autoplayBopTime = BOP_DURATION;
    }

    public void toggleSpeedFromKeyboard() {
        // E must not unpause the game or change speed while paused.
        if (speedState == 0) return;

        cycleSpeed();
        speedBopTime = BOP_DURATION;
    }

    public void togglePauseFromKeyboard() {
        if (speedState == 0) {
            speedState = lastNonPaused;
        } else {
            lastNonPaused = speedState;
            speedState = 0;
        }

        speedBopTime = BOP_DURATION;
        notifySpeedChanged();
    }

    public void bopPlayButtonFromKeyboard() {
        playBopTime = BOP_DURATION;
    }

    public void resetControls() {
        speedState = 1;
        lastNonPaused = 1;
        autoplay = false;
        notifySpeedChanged();
    }

    private void cycleSpeed() {
        if (speedState == 1) {
            speedState = 2;
            lastNonPaused = 2;
        } else {
            speedState = 1;
            lastNonPaused = 1;
        }

        notifySpeedChanged();
    }

    private void notifySpeedChanged() {
        if (listener != null) listener.onSpeedChanged(getSpeedMultiplier());
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float x = getX();
        float y = getY();
        batch.setColor(Color.WHITE);
        batch.draw(waveTexture, x + WAVE_X, y + WAVE_Y, 132f, 150f);

        GlyphLayout layout = new GlyphLayout();

        // Wave label.
        // Wave / Endless label.
        waveLabelFont.setColor(Color.WHITE);

        String label = waveNumber > 50 ? "Endless" : "Wave";

        GlyphLayout labelLayout = new GlyphLayout();
        labelLayout.setText(waveLabelFont, label);

        // Shrink the text if necessary to fit the counter.
        float labelScale = Math.min(1f, 108f / Math.max(1f, labelLayout.width));
        waveLabelFont.getData().setScale(labelScale);

        labelLayout.setText(waveLabelFont, label);
        float labelWidth = labelLayout.width;

        waveLabelFont.draw(batch, label,
            x + WAVE_X + (132f - labelWidth) / 2f,
            y + 153f);

        // Two-pixel black outline around the wave number.
        String number = String.valueOf(waveNumber);

        layout.setText(waveNumberFont, number);
        float originalWidth = layout.width;

        float numberScale = Math.min(1f, 108f / Math.max(1f, originalWidth));
        waveNumberFont.getData().setScale(numberScale);

        layout.setText(waveNumberFont, number);
        float numberWidth = layout.width;

        float numberX = x + WAVE_X + (132f - numberWidth) / 2f;
        float numberY = y + 118f;

        waveNumberFont.setColor(Color.BLACK);
        for (int ox = -2; ox <= 2; ox++) {
            for (int oy = -2; oy <= 2; oy++) {
                if (Math.abs(ox) == 2 || Math.abs(oy) == 2) {
                    waveNumberFont.draw(batch, number, numberX + ox, numberY + oy);
                }
            }
        }
        waveNumberFont.setColor(Color.WHITE);
        waveNumberFont.draw(batch, number, numberX, numberY);
        waveNumberFont.getData().setScale(1f);

        Texture playTexture = waveActive ? playOnTexture : playOffTexture;

        drawBopButton(batch, playTexture,
            x + PLAY_X, y + PLAY_Y, 203f, playBopTime);

        drawBopButton(batch,
            autoplay ? autoplayOnTexture : autoplayOffTexture,
            x + AUTOPLAY_X, y + SMALL_BUTTON_Y,
            SMALL_BUTTON_SIZE, autoplayBopTime);

        Texture speedTexture = speedState == 0 ? speedPauseTexture
            : speedState == 1 ? speed1xTexture : speed2xTexture;

        drawBopButton(batch, speedTexture,
            x + SPEED_X, y + SMALL_BUTTON_Y,
            SMALL_BUTTON_SIZE, speedBopTime);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        waveTexture.dispose();
        playOnTexture.dispose(); playOffTexture.dispose();
        autoplayOnTexture.dispose(); autoplayOffTexture.dispose();
        speed1xTexture.dispose(); speed2xTexture.dispose(); speedPauseTexture.dispose();
        waveLabelFont.dispose(); waveNumberFont.dispose();
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        playBopTime = Math.max(0f, playBopTime - delta);
        autoplayBopTime = Math.max(0f, autoplayBopTime - delta);
        speedBopTime = Math.max(0f, speedBopTime - delta);
    }

    private float getBopScale(float remainingTime) {
        if (remainingTime <= 0f) return 1f;

        float progress = 1f - remainingTime / BOP_DURATION;
        return 1f - BOP_STRENGTH * (float) Math.sin(progress * Math.PI);
    }

    private void drawBopButton(Batch batch, Texture texture,
                               float x, float y, float size, float remainingTime) {
        float scale = getBopScale(remainingTime);
        float scaledSize = size * scale;

        batch.draw(texture,
            x + (size - scaledSize) / 2f,
            y + (size - scaledSize) / 2f,
            scaledSize,
            scaledSize);
    }

    @Override
    public Actor hit(float x, float y, boolean touchable) {
        if (touchable && getTouchable() != Touchable.enabled) {
            return null;
        }

        boolean onAutoplay = inside(
            x, y, AUTOPLAY_X, SMALL_BUTTON_Y, SMALL_BUTTON_SIZE
        );

        boolean onSpeed = inside(
            x, y, SPEED_X, SMALL_BUTTON_Y, SMALL_BUTTON_SIZE
        );

        boolean onPlay = inside(x, y, PLAY_X, PLAY_Y, 203f);

        return onAutoplay || onSpeed || onPlay ? this : null;
    }
}
