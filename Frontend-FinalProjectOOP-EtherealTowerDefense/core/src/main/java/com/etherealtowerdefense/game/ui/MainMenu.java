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
    private static final float[] BUTTON_Y = {455f, 365f, 275f, 185f, 95f};
    private static final String[] BUTTON_LABELS = {"New Game", "Continue", "Register", "Login", "Quit Game"};
    private static final String[] BUTTON_ICONS = {
        "icons/icon_play.png",
        "icons/icon_save.png",
        "icons/icon_settings.png",
        "icons/icon_settings.png",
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
    private boolean leaderboardVisible = true;
    private final BitmapFont smallFont = FontFactory.get(24);
    private final BitmapFont leaderboardFont = FontFactory.get(26);

    private final Texture background, logo, panel, highlighter, selectMap, papago, melinde;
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
        this.leaderboardVisible = visible;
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
        batch.draw(panel, 80f + slide, 85f, 567f, 523f);
        batch.draw(logo, 18f + slide, 485f + logoBob, 700f, 420f);

        float highlightX = 96f + slide;
        batch.draw(highlighter, highlightX, highlightY, 523f, 82f);

        for (int i = 0; i < BUTTON_COUNT; i++) {
            boolean selected = i == hoveredButton;
            Color c = selected ? Color.BLACK : Color.WHITE;
            batch.setColor(c.r, c.g, c.b, visibility);
            float iconSize = i == 2 ? 48f : 44f;
            batch.draw(icons[i], 215f + slide, BUTTON_Y[i] + 18f, iconSize, iconSize);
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
            setLeaderboardVisible(true);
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
        beginTransition(1f);
    }

    private void drawLeaderboardPanel() {
        if (!leaderboardVisible || transition > 0.001f) return;

        leaderboardRefreshTimer += Gdx.graphics.getDeltaTime();
        if (leaderboardRefreshTimer > 12f) {
            leaderboardRefreshTimer = 0f;
            requestLeaderboardRefresh();
        }

        float panelX = 980f;
        float panelY = 120f;
        float panelW = 560f;
        float panelH = 520f;
        batch.setColor(0f, 0f, 0f, 0.55f);
        batch.draw(highlighter, panelX, panelY, panelW, panelH);
        batch.setColor(Color.WHITE);

        leaderboardFont.setColor(Color.WHITE);
        leaderboardFont.draw(batch, "LEADERBOARD", panelX + 22f, panelY + panelH - 18f);

        SessionManager session = SessionManager.get();
        if (session.isLoggedIn()) {
            smallFont.setColor(0.75f, 0.95f, 1f, 1f);
            String personal = "Hi " + session.getUsername() + "  |  Wave: " + session.getPersonalBestWave()
                + "  Rank: " + (session.getPersonalRank() <= 0 ? "-" : "#" + session.getPersonalRank());
            smallFont.draw(batch, personal, panelX + 22f, panelY + panelH - 52f);
        } else {
            smallFont.setColor(0.85f, 0.85f, 0.85f, 1f);
            smallFont.draw(batch, "Please login", panelX + 22f, panelY + panelH - 52f);
        }

        float y = panelY + panelH - 90f;
        if (!leaderboardError.isEmpty()) {
            smallFont.setColor(1f, 0.5f, 0.45f, 1f);
            smallFont.draw(batch, leaderboardError, panelX + 22f, y);
            return;
        }

        smallFont.setColor(0.9f, 0.92f, 0.95f, 1f);
        if (leaderboardRows.isEmpty()) {
            smallFont.draw(batch, "No data", panelX + 22f, y);
            return;
        }

        for (int i = 0; i < Math.min(8, leaderboardRows.size()); i++) {
            BackendApiClient.LeaderboardRow row = leaderboardRows.get(i);
            String line = row.rank() + ". " + row.username() + "  wave " + row.wave();
            smallFont.draw(batch, line, panelX + 22f, y);
            y -= 34f;
        }
        smallFont.setColor(Color.WHITE);
        leaderboardFont.setColor(Color.WHITE);
    }

    public void resetToMainMenu() {
        transition = 0f;
        transitionFrom = transitionTo = 0f;
        transitionTimer = TRANSITION_TIME;
        hoveredButton = 0;
        highlightY = BUTTON_Y[0];
        introTimer = 0f;
        panelSlide = -720f;
        setLeaderboardVisible(true);
    }

    public void resize(int width, int height) { viewport.update(width, height, true); }

    public void dispose() {
        if (disposed) return;
        disposed = true;
        batch.dispose();
        background.dispose(); logo.dispose(); panel.dispose(); highlighter.dispose();
        selectMap.dispose(); papago.dispose(); melinde.dispose();
        for (Texture icon : icons) icon.dispose();
    }
}
