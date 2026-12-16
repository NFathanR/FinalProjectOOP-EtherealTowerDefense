package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.etherealtowerdefense.game.factories.FontFactory;

public final class PauseMenuOverlay extends InputAdapter implements Disposable {

    public interface Actions {
        void onResume();
        void onMainMenu();
        void onQuit();
    }

    private enum Screen {
        PAUSE,
        CONFIRM_MAIN_MENU,
        CONFIRM_QUIT
    }

    private static final float WIDTH = 1600f;
    private static final float HEIGHT = 900f;
    private static final float PANEL_WIDTH = 567f;
    private static final float PANEL_HEIGHT = 490f;
    private static final float PANEL_X = (WIDTH - PANEL_WIDTH) / 2f;
    private static final float PANEL_Y = (HEIGHT - PANEL_HEIGHT) / 2f;
    private static final float HIGHLIGHT_X = PANEL_X + 16f;
    private static final float HIGHLIGHT_WIDTH = 523f;
    private static final float OPTION_HEIGHT = 82f;
    private static final float[] PAUSE_OPTION_Y = {
        PANEL_Y + 250f,
        PANEL_Y + 160f,
        PANEL_Y + 70f
    };
    private static final float[] CONFIRM_OPTION_Y = {
        PANEL_Y + 170f,
        PANEL_Y + 80f
    };
    private static final String[] PAUSE_LABELS = {"Continue", "Main Menu", "Quit Game"};
    private static final String[] CONFIRM_LABELS = {"Yes", "No"};

    private final Actions actions;
    private final SpriteBatch batch = new SpriteBatch();
    private final FitViewport viewport = new FitViewport(WIDTH, HEIGHT);
    private final Vector2 mouse = new Vector2();
    private final GlyphLayout layout = new GlyphLayout();
    private final NinePatch panel;
    private final Texture highlighter;
    private final Texture overlayPixel;
    private final BitmapFont menuFont = FontFactory.get(34);
    private final BitmapFont titleFont = FontFactory.get(42);

    private Screen screen = Screen.PAUSE;
    private int hoveredOption;
    private float highlightY = PAUSE_OPTION_Y[0];
    private boolean open;
    private boolean disposed;

    public PauseMenuOverlay(Actions actions) {
        this.actions = actions;
        Texture panelTexture = load("ui/mainmenu/mainmenu_select.png");
        panel = new NinePatch(panelTexture, 4, 4, 116, 52);
        highlighter = load("ui/mainmenu/option_highlighter.png");

        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        overlayPixel = new Texture(pixel);
        pixel.dispose();
    }

    private Texture load(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
        screen = Screen.PAUSE;
        hoveredOption = 0;
        highlightY = PAUSE_OPTION_Y[0];
    }

    public void close() {
        open = false;
    }

    public void render(float delta) {
        if (!open) return;
        float[] optionY = getOptionPositions();
        highlightY += (optionY[hoveredOption] - highlightY) * Math.min(1f, delta * 15f);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.setColor(0f, 0f, 0f, 0.62f);
        batch.draw(overlayPixel, 0f, 0f, WIDTH, HEIGHT);
        batch.setColor(Color.WHITE);
        panel.draw(batch, PANEL_X, PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT);

        String title = getTitle();
        titleFont.setColor(Color.WHITE);
        layout.setText(titleFont, title);
        titleFont.draw(batch, layout, PANEL_X + (PANEL_WIDTH - layout.width) / 2f, PANEL_Y + PANEL_HEIGHT - 65f);

        String[] labels = getLabels();
        for (int i = 0; i < labels.length; i++) {
            float y = optionY[i];
            if (i == hoveredOption) {
                batch.setColor(Color.WHITE);
                batch.draw(highlighter, HIGHLIGHT_X, highlightY, HIGHLIGHT_WIDTH, OPTION_HEIGHT);
            }

            Color color = i == hoveredOption ? Color.BLACK : Color.WHITE;
            menuFont.setColor(color);
            layout.setText(menuFont, labels[i]);
            menuFont.draw(batch, layout, PANEL_X + (PANEL_WIDTH - layout.width) / 2f, y + 52f);
        }

        batch.setColor(Color.WHITE);
        menuFont.setColor(Color.WHITE);
        titleFont.setColor(Color.WHITE);
        batch.end();
    }

    private String getTitle() {
        switch (screen) {
            case CONFIRM_MAIN_MENU:
            case CONFIRM_QUIT:
                return "Are you sure?";
            default:
                return "Pause Menu";
        }
    }

    private String[] getLabels() {
        switch (screen) {
            case CONFIRM_MAIN_MENU:
            case CONFIRM_QUIT:
                return CONFIRM_LABELS;
            default:
                return PAUSE_LABELS;
        }
    }

    private float[] getOptionPositions() {
        return screen == Screen.PAUSE ? PAUSE_OPTION_Y : CONFIRM_OPTION_Y;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        viewport.unproject(mouse.set(screenX, screenY));
        int option = findOption(mouse.x, mouse.y);
        if (option >= 0) hoveredOption = option;
        return open;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (!open || button != Input.Buttons.LEFT) return false;
        viewport.unproject(mouse.set(screenX, screenY));
        int option = findOption(mouse.x, mouse.y);
        if (option >= 0) {
            hoveredOption = option;
            activate(option);
        }
        return true;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (!open) return false;
        if (keycode == Input.Keys.ESCAPE) {
            if (screen == Screen.PAUSE) {
                actions.onResume();
            } else {
                screen = Screen.PAUSE;
                hoveredOption = 0;
            }
            return true;
        }
        if (keycode == Input.Keys.UP || keycode == Input.Keys.W) {
            hoveredOption = (hoveredOption - 1 + getLabels().length) % getLabels().length;
            return true;
        }
        if (keycode == Input.Keys.DOWN || keycode == Input.Keys.S) {
            hoveredOption = (hoveredOption + 1) % getLabels().length;
            return true;
        }
        if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
            activate(hoveredOption);
            return true;
        }
        return false;
    }

    private int findOption(float x, float y) {
        if (!open || x < HIGHLIGHT_X || x > HIGHLIGHT_X + HIGHLIGHT_WIDTH) return -1;
        float[] positions = getOptionPositions();
        for (int i = 0; i < positions.length; i++) {
            if (y >= positions[i] && y <= positions[i] + OPTION_HEIGHT) return i;
        }
        return -1;
    }

    private void activate(int option) {
        if (screen == Screen.PAUSE) {
            switch (option) {
                case 0:
                    actions.onResume();
                    break;
                case 1:
                    screen = Screen.CONFIRM_MAIN_MENU;
                    hoveredOption = 0;
                    break;
                case 2:
                    screen = Screen.CONFIRM_QUIT;
                    hoveredOption = 0;
                    break;
                default:
                    break;
            }
            return;
        }

        if (option == 0) {
            if (screen == Screen.CONFIRM_MAIN_MENU) actions.onMainMenu();
            else actions.onQuit();
        } else {
            screen = Screen.PAUSE;
            hoveredOption = 0;
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        if (disposed) return;
        disposed = true;
        batch.dispose();
        panel.getTexture().dispose();
        highlighter.dispose();
        overlayPixel.dispose();
    }
}
