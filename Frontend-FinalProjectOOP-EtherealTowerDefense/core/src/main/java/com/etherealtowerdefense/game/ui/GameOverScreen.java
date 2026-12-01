package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.ArrayList;
import java.util.List;

public class GameOverScreen implements Disposable {
    private static final float WIDTH = 1600f;
    private static final float HEIGHT = 900f;
    private static final float VIDEO_FPS = 24f;
    private static final float INTRO_DURATION = 0.48f;
    private static final float HOLD_DURATION = 2f;
    private static final float RISE_SPEED = 300f;
    private static final float VIDEO_FINAL_Y_OFFSET = -60f;
    private static final float BUTTON_FINAL_Y = 300f;
    private static final float BUTTON_GAP = 90f;
    private static final float BUTTON_START_Y = -120f;

    private final Stage stage;
    private final List<Texture> videoFrames = new ArrayList<>();
    private final List<Texture> uiTextures = new ArrayList<>();
    private final ShaderProgram monochromeShader;
    private final Runnable onRestart;
    private final Runnable onMainMenu;
    private float elapsed;
    private boolean disposed;

    public GameOverScreen(Runnable onRestart, Runnable onMainMenu) {
        this.onRestart = onRestart;
        this.onMainMenu = onMainMenu;
        stage = new Stage(new FitViewport(WIDTH, HEIGHT));

        String vertexShader =
            "attribute vec4 a_position;\n" +
                "attribute vec4 a_color;\n" +
                "attribute vec2 a_texCoord0;\n" +
                "uniform mat4 u_projTrans;\n" +
                "varying vec4 v_color;\n" +
                "varying vec2 v_texCoords;\n" +
                "void main() {\n" +
                "    v_color = a_color;\n" +
                "    v_texCoords = a_texCoord0;\n" +
                "    gl_Position = u_projTrans * a_position;\n" +
                "}";
        String fragmentShader =
            "#ifdef GL_ES\n" +
                "precision mediump float;\n" +
                "#endif\n" +
                "uniform sampler2D u_texture;\n" +
                "uniform float u_grayAmount;\n" +
                "varying vec4 v_color;\n" +
                "varying vec2 v_texCoords;\n" +
                "void main() {\n" +
                "    vec4 color = texture2D(u_texture, v_texCoords) * v_color;\n" +
                "    float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));\n" +
                "    color.rgb = mix(color.rgb, vec3(gray), u_grayAmount);\n" +
                "    gl_FragColor = color;\n" +
                "}";
        ShaderProgram.pedantic = false;
        monochromeShader = new ShaderProgram(vertexShader, fragmentShader);
        if (!monochromeShader.isCompiled()) {
            throw new RuntimeException("Monochrome shader compilation failed: " + monochromeShader.getLog());
        }

        loadFrames("ui/gameover_video/frame_", 67, ".jpg", videoFrames);
        createButtons();
    }

    private void loadFrames(String prefix, int count, String suffix, List<Texture> destination) {
        for (int i = 1; i <= count; i++) {
            String path = prefix + String.format(java.util.Locale.ROOT, "%03d", i) + suffix;
            Texture texture = new Texture(Gdx.files.internal(path));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            destination.add(texture);
        }
    }

    private void createButtons() {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = com.etherealtowerdefense.game.factories.FontFactory.get(34);
        style.fontColor = Color.WHITE;
        style.up = drawable(new Color(.35f, .38f, .44f, .96f));
        style.over = drawable(new Color(.52f, .56f, .63f, 1f));
        style.down = drawable(new Color(.22f, .25f, .31f, 1f));

        TextButton restart = new TextButton("RESTART", style);
        TextButton menu = new TextButton("MAIN MENU", style);
        restart.setSize(300f, 72f);
        menu.setSize(300f, 72f);
        restart.setPosition((WIDTH - 300f) / 2f, BUTTON_START_Y);
        menu.setPosition((WIDTH - 300f) / 2f, BUTTON_START_Y - BUTTON_GAP);
        restart.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (onRestart != null) onRestart.run();
            }
        });
        menu.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (onMainMenu != null) onMainMenu.run();
            }
        });

        float riseDuration = (BUTTON_FINAL_Y - BUTTON_START_Y) / RISE_SPEED;
        float buttonsStartTime = INTRO_DURATION + HOLD_DURATION;

        restart.addAction(Actions.sequence(
            Actions.delay(buttonsStartTime),
            Actions.moveTo((WIDTH - 300f) / 2f, BUTTON_FINAL_Y, riseDuration)
        ));
        menu.addAction(Actions.sequence(
            Actions.delay(buttonsStartTime),
            Actions.moveTo((WIDTH - 300f) / 2f, BUTTON_FINAL_Y - BUTTON_GAP, riseDuration)
        ));
        stage.addActor(restart);
        stage.addActor(menu);
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable drawable(Color color) {
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1,
            com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        uiTextures.add(texture);
        return new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(texture));
    }

    public Stage getStage() { return stage; }

    /** Call before drawing the gameplay SpriteBatch to gradually desaturate its contents. */
    public void applyMonochrome(SpriteBatch batch) {
        if (disposed) return;
        batch.setShader(monochromeShader);
        monochromeShader.setUniformf("u_grayAmount", getMonochromeAmount());
    }

    public float getMonochromeAmount() {
        return Math.min(1f, elapsed / 2.5f);
    }

    public void render(float delta) {
        if (disposed) return;
        stage.getViewport().apply();
        SpriteBatch batch = (SpriteBatch) stage.getBatch();
        batch.begin();

        float intro = Math.min(1f, elapsed / INTRO_DURATION);
        float scale = 10f - 8.75f * intro;
        float alpha = 0.80f * intro;
        float lift = elapsed <= INTRO_DURATION + HOLD_DURATION
            ? 0f : Math.min(150f, (elapsed - INTRO_DURATION - HOLD_DURATION) * RISE_SPEED);
        Texture video = videoFrames.get(((int) (elapsed * VIDEO_FPS)) % videoFrames.size());
        float videoWidth = 1920f * scale;
        float videoHeight = 1080f * scale;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(video, (WIDTH - videoWidth) / 2f,
            (HEIGHT - videoHeight) / 2f + VIDEO_FINAL_Y_OFFSET + lift, videoWidth, videoHeight);
        batch.setColor(Color.WHITE);
        batch.end();

        stage.act(delta);
        stage.draw();
        elapsed += delta;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void dispose() {
        if (disposed) return;
        disposed = true;
        stage.dispose();
        for (Texture texture : videoFrames) texture.dispose();
        for (Texture texture : uiTextures) texture.dispose();
        monochromeShader.dispose();
    }
}
