package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.etherealtowerdefense.game.factories.FontFactory;
import com.etherealtowerdefense.game.network.BackendApiClient;
import com.etherealtowerdefense.game.network.SessionManager;

import java.util.ArrayList;
import java.util.List;

import java.util.function.IntConsumer;

public class MainMenu extends InputAdapter {

    public interface MenuListener {
        void onNewGame();
        void onContinue();
        void onRegister();
        void onLogin();
    }

    public interface LeaderboardDataSource {
        void refreshLeaderboard(LeaderboardCallback callback);
    }

    public interface LeaderboardCallback {
        void onLoaded(List<BackendApiClient.LeaderboardRow> rows, String errorMessage);
    }

    private static final int BUTTON_COUNT = 5;
    private static final float W = 1600f, H = 900f;
    private static final float TRANSITION_TIME = 0.85f;
    private static final float LEADERBOARD_X = 980f;
    private static final float LEADERBOARD_Y = 120f;
    private static final float LEADERBOARD_WIDTH = 567f;
    private static final float LEADERBOARD_HEIGHT = 592f;
    private static final float LEADERBOARD_PEEK_HEIGHT = 56f;
    private static final float LEADERBOARD_HEADER_HEIGHT = 116f;
    private static final float LEADERBOARD_ANIMATION_TIME = 0.65f;
    private static final float CLOSED_LEADERBOARD_OPACITY = 1f;
    private static final float HIDDEN_LEADERBOARD_Y = LEADERBOARD_PEEK_HEIGHT - LEADERBOARD_HEIGHT;
    private static final float[] BUTTON_Y = {455f, 365f, 275f, 185f, 95f};
    private static final String[] BUTTON_LABELS = {"New Game", "Continue", "Register", "Login", "Quit Game"};
    private static final String[] BUTTON_ICONS = {
        "icons/icon_play.png",
        "icons/icon_save.png",
        "icons/icon_signup.png",
        "icons/icon_login.png",
        "icons/icon_exit.png"
    };

    private final SpriteBatch batch = new SpriteBatch();
    private final FitViewport viewport = new FitViewport(W, H);
    private final Vector2 mouse = new Vector2();
    private final IntConsumer onMapSelected;
    private MenuListener menuListener;
    private LeaderboardDataSource leaderboardSource;
    private final List<BackendApiClient.LeaderboardRow> leaderboardRows = new ArrayList<>();
    private String leaderboardError = "";
    private float leaderboardRefreshTimer = 0f;
    private boolean leaderboardVisible = false;
    private float leaderboardY = HIDDEN_LEADERBOARD_Y;
    private float leaderboardStartY = HIDDEN_LEADERBOARD_Y;
    private float leaderboardTargetY = HIDDEN_LEADERBOARD_Y;
    private float leaderboardOpacity = CLOSED_LEADERBOARD_OPACITY;
    private float leaderboardStartOpacity = CLOSED_LEADERBOARD_OPACITY;
    private float leaderboardTargetOpacity = CLOSED_LEADERBOARD_OPACITY;
    private float leaderboardAnimation = LEADERBOARD_ANIMATION_TIME;
    private final BitmapFont smallFont = FontFactory.get(24);

    private final Texture background, logo, panel, highlighter, selectMap, papago, melinde, leaderboardBackground;
    private final Texture[] icons = new Texture[BUTTON_COUNT];
    private final BitmapFont menuFont = FontFactory.get(34);
    private final BitmapFont mapFont = FontFactory.get(58);
    private final GlyphLayout layout = new GlyphLayout();

    private int hoveredButton = 0;
    private int hoveredMap = -1;
    private float papagoBob = 0f;
    private float melindeBob = 0f;
    private float highlightY = BUTTON_Y[0];
    private float transition = 0f; // 0 = main menu, 1 = map selection
    private float transitionFrom = 0f, transitionTo = 0f, transitionTimer = TRANSITION_TIME;
    private float introTimer = 0f;
    private float elapsed = 0f;
    private float panelSlide = -720f;
    private float logoBob = 0f;
    private boolean disposed = false;

    public MainMenu(IntConsumer onMapSelected) {
        this.onMapSelected = onMapSelected;
        background = load("mainmenu/mainmenu_bg.png");
        logo = load("mainmenu/etherealtd_logo.png");
        panel = load("mainmenu/mainmenu_select.png");
        highlighter = load("mainmenu/option_highlighter.png");
        selectMap = load("mainmenu/selectyourmap.png");
        papago = load("mainmenu/papago_hollow.png");
        melinde = load("mainmenu/melinde_hollow.png");
        leaderboardBackground = load("mainmenu/leaderboard.png");
        for (int i = 0; i < icons.length; i++) icons[i] = load(BUTTON_ICONS[i]);
        menuFont.setColor(Color.WHITE);
        mapFont.setColor(Color.WHITE);
    }

    private Texture load(String path) {
        Texture texture = new Texture(Gdx.files.internal(path.startsWith("icons/") ? path : "ui/" + path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    public InputAdapter getInputProcessor() { return this; }

    public void setLeaderboardVisible(boolean visible) {
        if (leaderboardVisible == visible) return;
        this.leaderboardVisible = visible;
        leaderboardStartY = leaderboardY;
        leaderboardTargetY = visible ? LEADERBOARD_Y : HIDDEN_LEADERBOARD_Y;
        leaderboardStartOpacity = leaderboardOpacity;
        leaderboardTargetOpacity = visible ? 1f : CLOSED_LEADERBOARD_OPACITY;
        leaderboardAnimation = 0f;
    }

    private void updateLeaderboardPosition(float delta) {
        if (leaderboardAnimation >= LEADERBOARD_ANIMATION_TIME) return;
        leaderboardAnimation = Math.min(LEADERBOARD_ANIMATION_TIME, leaderboardAnimation + delta);
        float progress = Interpolation.smooth.apply(leaderboardAnimation / LEADERBOARD_ANIMATION_TIME);
        leaderboardY = leaderboardStartY + (leaderboardTargetY - leaderboardStartY) * progress;
        leaderboardOpacity = leaderboardStartOpacity
            + (leaderboardTargetOpacity - leaderboardStartOpacity) * progress;
    }

    private boolean isLeaderboardHeaderClicked() {
        float panelTop = leaderboardY + LEADERBOARD_HEIGHT;
        float headerBottom = Math.max(0f, panelTop - LEADERBOARD_HEADER_HEIGHT);
        float headerTop = Math.min(H, panelTop);
        float panelX = LEADERBOARD_X - 720f * transition;
        return mouse.x >= panelX && mouse.x <= panelX + LEADERBOARD_WIDTH
            && mouse.y >= headerBottom && mouse.y <= headerTop;
    }

    public void render(float delta) {
        delta = Math.min(delta, 0.05f);
        elapsed += delta;
        introTimer = Math.min(1f, introTimer + delta / 1.15f);
        float intro = Interpolation.pow3Out.apply(introTimer);
        panelSlide = -720f * (1f - intro);
        logoBob = (float)Math.sin(elapsed * 1.65f) * 8f;

        if (transitionTimer < TRANSITION_TIME) {
            transitionTimer = Math.min(TRANSITION_TIME, transitionTimer + delta);
            float a = Interpolation.smooth.apply(transitionTimer / TRANSITION_TIME);
            transition = transitionFrom + (transitionTo - transitionFrom) * a;
        }
        updateLeaderboardPosition(delta);
        highlightY += (BUTTON_Y[hoveredButton] - highlightY) * Math.min(1f, delta * 15f);

        float targetPapagoBob = hoveredMap == 1 ? 14f : 0f;
        float targetMelindeBob = hoveredMap == 2 ? 14f : 0f;

        papagoBob += (targetPapagoBob - papagoBob) * Math.min(1f, delta * 12f);
        melindeBob += (targetMelindeBob - melindeBob) * Math.min(1f, delta * 12f);

        ScreenUtils.clear(0.05f, 0.04f, 0.04f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawBackground();
        drawMainMenu(intro);
        drawMapSelection();
        drawLeaderboardPanel();
        batch.end();
    }

    private void drawBackground() {
        float driftX = (float)Math.cos(elapsed * 0.48f) * 5.5f;
        float driftY = (float)Math.sin(elapsed * 0.48f) * 4.0f;
        float zoom = 1.045f - 0.045f * Interpolation.pow3Out.apply(introTimer);
        float bw = 2238f * (900f / 903f) * zoom;
        float bh = 903f * (900f / 903f) * zoom;
        float x = driftX - 500f * transition;
        float y = (H - bh) / 2f + driftY;
        batch.setColor(Color.WHITE);
        batch.draw(background, x, y, bw, bh);
    }

    private void drawMainMenu(float intro) {
        float visibility = 1f - transition;
        if (visibility <= 0.001f) return;
        batch.setColor(1f, 1f, 1f, visibility);

        float slide = panelSlide - (720f * transition);
        batch.draw(panel, 80f + slide, 40f, 567f, 592f);
        batch.draw(logo, 18f + slide, 505f + logoBob, 700f, 420f);

        float highlightX = 96f + slide;
        batch.draw(highlighter, highlightX, highlightY, 523f, 82f);

        for (int i = 0; i < BUTTON_COUNT; i++) {
            boolean selected = i == hoveredButton;
            Color c = selected ? Color.BLACK : Color.WHITE;
            batch.setColor(c.r, c.g, c.b, visibility);
            float iconWidth = 44f;
            float iconHeight = i == 2 || i == 3 ? 48f : 44f;
            batch.draw(icons[i], 215f + slide, BUTTON_Y[i] + (82f - iconHeight) / 2f, iconWidth, iconHeight);
            menuFont.setColor(c.r, c.g, c.b, visibility);
            layout.setText(menuFont, BUTTON_LABELS[i]);
            menuFont.draw(batch, layout, 306f + slide, BUTTON_Y[i] + 52f);
        }
        batch.setColor(1f, 1f, 1f, 1f);
        menuFont.setColor(Color.WHITE);
    }

    private void drawMapSelection() {
        float a = transition;
        if (a <= 0.001f) return;
        batch.setColor(1f, 1f, 1f, a);

        float x = 1035f + (1f - a) * 520f;
        batch.draw(selectMap, x - 35f, 730f, 545f, 76f);
        batch.draw(papago, x, 405f + papagoBob, 460f, 275f);
        batch.draw(melinde, x, 175f + melindeBob, 460f, 163f);
        batch.setColor(Color.WHITE);
    }

    private void beginTransition(float target) {
        transitionFrom = transition;
        transitionTo = target;
        transitionTimer = 0f;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        viewport.unproject(mouse.set(screenX, screenY));

        if (transition < 0.5f) {
            hoveredMap = -1;
            int found = -1;
            for (int i = 0; i < BUTTON_COUNT; i++) {
                float y = BUTTON_Y[i];
                if (mouse.x >= 96f && mouse.x <= 619f && mouse.y >= y && mouse.y <= y + 82f) {
                    found = i;
                    break;
                }
            }
            if (found >= 0) hoveredButton = found;
        } else if (transition >= 0.95f && transitionTimer >= TRANSITION_TIME) {
            hoveredMap = -1;
            if (mouse.x >= 1000f && mouse.x <= 1530f && mouse.y >= 395f && mouse.y <= 690f) {
                hoveredMap = 1;
            } else if (mouse.x >= 1000f && mouse.x <= 1530f && mouse.y >= 165f && mouse.y <= 345f) {
                hoveredMap = 2;
            }
        } else {
            hoveredMap = -1;
        }
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) return false;
        viewport.unproject(mouse.set(screenX, screenY));
        if (transition < 0.5f) {
            if (isLeaderboardHeaderClicked()) {
                setLeaderboardVisible(!leaderboardVisible);
                return true;
            }
            for (int i = 0; i < BUTTON_COUNT; i++) {
                float y = BUTTON_Y[i];
                if (mouse.x >= 96f && mouse.x <= 619f && mouse.y >= y && mouse.y <= y + 82f) {
                    hoveredButton = i;
                    switch (i) {
                        case 0:
                            setLeaderboardVisible(false);
                            if (menuListener != null) menuListener.onNewGame();
                            else beginTransition(1f);
                            break;
                        case 1:
                            setLeaderboardVisible(false);
                            if (menuListener != null) menuListener.onContinue();
                            break;
                        case 2:
                            setLeaderboardVisible(false);
                            if (menuListener != null) menuListener.onRegister();
                            break;
                        case 3:
                            setLeaderboardVisible(false);
                            if (menuListener != null) menuListener.onLogin();
                            break;
                        case 4:
                            Gdx.app.exit();
                            break;
                        default:
                            break;
                    }
                    return true;
                }
            }
        } else if (transition > 0.5f && transitionTimer >= TRANSITION_TIME) {
            if (mouse.x >= 1000f && mouse.x <= 1530f && mouse.y >= 395f && mouse.y <= 690f) {
                onMapSelected.accept(1);
                return true;
            }
            if (mouse.x >= 1000f && mouse.x <= 1530f && mouse.y >= 165f && mouse.y <= 345f) {
                onMapSelected.accept(2);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.ESCAPE && transition > 0f) {
            beginTransition(0f);
            return true;
        }
        return false;
    }

    public void setMenuListener(MenuListener listener) {
        this.menuListener = listener;
    }

    public void setLeaderboardDataSource(LeaderboardDataSource source) {
        this.leaderboardSource = source;
        requestLeaderboardRefresh();
    }

    public void requestLeaderboardRefresh() {
        if (leaderboardSource == null) return;
        leaderboardSource.refreshLeaderboard((rows, error) -> {
            leaderboardRows.clear();
            if (rows != null) leaderboardRows.addAll(rows);
            leaderboardError = error == null ? "" : error;
        });
    }

    public void beginMapSelection() {
        setLeaderboardVisible(false);
        beginTransition(1f);
    }

    private void drawLeaderboardPanel() {
        if (leaderboardVisible && transition <= 0.001f) {
            leaderboardRefreshTimer += Gdx.graphics.getDeltaTime();
            if (leaderboardRefreshTimer > 12f) {
                leaderboardRefreshTimer = 0f;
                requestLeaderboardRefresh();
            }
        }

        float opacity = leaderboardOpacity * (1f - transition);
        if (opacity <= 0.001f) return;

        float panelX = LEADERBOARD_X - 720f * transition;
        batch.setColor(1f, 1f, 1f, opacity);
        batch.draw(leaderboardBackground, panelX, leaderboardY, LEADERBOARD_WIDTH, LEADERBOARD_HEIGHT);
        batch.setColor(Color.WHITE);

        float contentTop = leaderboardY + LEADERBOARD_HEIGHT - 140f;

        SessionManager session = SessionManager.get();
        if (session.isLoggedIn()) {
            smallFont.setColor(0.75f, 0.95f, 1f, opacity);
            String personal = "Hi " + session.getUsername() + "  |  Wave: " + session.getPersonalBestWave()
                + "  Rank: " + (session.getPersonalRank() <= 0 ? "-" : "#" + session.getPersonalRank());
            smallFont.draw(batch, personal, panelX + 22f, contentTop);
        } else {
            smallFont.setColor(0.85f, 0.85f, 0.85f, opacity);
            smallFont.draw(batch, "Please login", panelX + 22f, contentTop);
        }

        float y = contentTop - 40f;
        if (!leaderboardError.isEmpty()) {
            smallFont.setColor(1f, 0.5f, 0.45f, opacity);
            smallFont.draw(batch, leaderboardError, panelX + 22f, y);
            smallFont.setColor(Color.WHITE);
            return;
        }

        smallFont.setColor(0.9f, 0.92f, 0.95f, opacity);
        if (leaderboardRows.isEmpty()) {
            smallFont.draw(batch, "No data", panelX + 22f, y);
            smallFont.setColor(Color.WHITE);
            return;
        }

        for (int i = 0; i < Math.min(8, leaderboardRows.size()); i++) {
            BackendApiClient.LeaderboardRow row = leaderboardRows.get(i);
            String line = row.rank() + ". " + row.username() + "  wave " + row.wave();
            smallFont.draw(batch, line, panelX + 22f, y);
            y -= 34f;
        }
        smallFont.setColor(Color.WHITE);
    }

    public void resetToMainMenu() {
        transition = 0f;
        transitionFrom = transitionTo = 0f;
        transitionTimer = TRANSITION_TIME;
        hoveredButton = 0;
        highlightY = BUTTON_Y[0];
        introTimer = 0f;
        panelSlide = -720f;
        leaderboardVisible = false;
        leaderboardY = HIDDEN_LEADERBOARD_Y;
        leaderboardStartY = HIDDEN_LEADERBOARD_Y;
        leaderboardTargetY = HIDDEN_LEADERBOARD_Y;
        leaderboardOpacity = CLOSED_LEADERBOARD_OPACITY;
        leaderboardStartOpacity = CLOSED_LEADERBOARD_OPACITY;
        leaderboardTargetOpacity = CLOSED_LEADERBOARD_OPACITY;
        leaderboardAnimation = LEADERBOARD_ANIMATION_TIME;
    }

    public void resize(int width, int height) { viewport.update(width, height, true); }

    public void dispose() {
        if (disposed) return;
        disposed = true;
        batch.dispose();
        background.dispose(); logo.dispose(); panel.dispose(); highlighter.dispose();
        selectMap.dispose(); papago.dispose(); melinde.dispose();
        leaderboardBackground.dispose();
        for (Texture icon : icons) icon.dispose();
    }
}
