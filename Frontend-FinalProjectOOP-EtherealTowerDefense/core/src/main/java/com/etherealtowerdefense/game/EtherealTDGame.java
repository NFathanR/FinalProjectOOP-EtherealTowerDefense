package com.etherealtowerdefense.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.GL20; //Bantu transparan(sen)

import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etherealtowerdefense.game.commands.*;
import com.etherealtowerdefense.game.entities.*;
import com.etherealtowerdefense.game.factories.*;
import com.etherealtowerdefense.game.map.GameMap;
import com.etherealtowerdefense.game.map.Map1;
import com.etherealtowerdefense.game.map.Map2;
import com.etherealtowerdefense.game.observers.*;
import com.etherealtowerdefense.game.pools.*;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;
import com.etherealtowerdefense.game.states.*;
import com.etherealtowerdefense.game.ui.GameHUD;
import com.etherealtowerdefense.game.ui.TowerSidebar;
import com.etherealtowerdefense.game.ui.MainMenu;
import com.etherealtowerdefense.game.ui.GameOverScreen;
import com.etherealtowerdefense.game.network.BackendApiClient;
import com.etherealtowerdefense.game.network.SessionManager;
import com.etherealtowerdefense.game.ui.AuthOverlay;
import com.etherealtowerdefense.game.ui.DebugWindow;
import com.etherealtowerdefense.game.ui.PauseMenuOverlay;
import com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu;
import com.etherealtowerdefense.game.entities.enemyType.elite.FreddyFazbear;
import com.etherealtowerdefense.game.entities.enemyType.common.Freddle;
import com.badlogic.gdx.utils.TimeUtils;

//MUSIC by SEN
import com.etherealtowerdefense.game.audio.MusicManager;

//sfx
import com.etherealtowerdefense.game.audio.SoundManager;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EtherealTDGame extends ApplicationAdapter {

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private GameMap map;

    private Texture map1Overlay;
    private Texture map2Overlay;
    private int currentMapId = 2;
    // Height of the Tower Rack area below the map.
    private static final int RACK_HEIGHT = 180;
    private static final float WORLD_WIDTH = 1600f;
    private static final float WORLD_HEIGHT = 900f;
    private Viewport worldViewport;
    private OrthographicCamera worldCamera;
    // Font for Tower Rack placeholder labels.
    private BitmapFont rackFont;
    private final GlyphLayout shieldCountLayout = new GlyphLayout();

    private Texture cannonTexture;
    private Texture cannonRotorTexture;
    private Texture mortarTexture;
    private Texture caesarShieldTexture;
    private Texture cannonballTexture;
    private Texture rotorBulletTexture;
    private Texture mortarRoundTexture;
    private Texture mortarFireFieldTexture;
    private Texture mortarIceFieldTexture;
    private Texture blastCrawlerTexture;
    private Texture alpecaTexture;
    private Texture faunTexture;
    private Texture hoplitaiTexture;
    private Texture freddyTexture;
    private Texture girtablulluTexture;
    private Texture shieldIconTexture;

    private TowerFactory towerFactory;
    private EnemyFactory enemyFactory;
    private WaveManager waveManager;

    private ProjectilePool projectilePool;
    private EnemyPool enemyPool;
    private SplashIndicatorManager splashIndicators;

    private final List<Tower> towers = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();

    private GameEvents events;
    private GameState state = new PlayingState();

    private Tower previewTower;
    private Tower selectedTower;
    private Tower movingTower;
    private int movingTowerCost;
    private final Vector2 movingOriginalPosition = new Vector2();
    private boolean previewEnemy; // this should be unused tbh
    private final Vector2 mouseWorld = new Vector2();

    private boolean placementValid;
    private BuyTowerCommand.Kind placingKind;

    // menu
    private MainMenu menu;
    private PauseMenuOverlay pauseMenu;
    private GameState pausedGameplayState;
    private boolean inMenu = true;
    private InputAdapter gameInput;

    // hud
    private GameHUD hud;
    private DebugWindow debugWindow;
    private static final int MAX_BASE_HP = 100;
    private int baseHp = MAX_BASE_HP;
    private int denny = 1000;
    private float bossExplosionTimer;
    private final Vector2 bossExplosionPosition = new Vector2();
    private static final float BOSS_EXPLOSION_DURATION = 0.2f;
    private static final Color FREDDLE_EXPLOSION_COLOR = new Color(0.18f, 0.55f, 1f, 1f);

    // music by SEN
    private MusicManager musicManager;
    private boolean wasWaveActive = false;
    private GameOverScreen gameOverScreen;
    private boolean gameOver;

    //sfx
    private SoundManager soundManager;
    private static final int[] DEBUG_SEQUENCE = {
        Input.Keys.UP, Input.Keys.UP, Input.Keys.DOWN, Input.Keys.DOWN,
        Input.Keys.LEFT, Input.Keys.RIGHT, Input.Keys.LEFT, Input.Keys.RIGHT
    };
    private int debugSequenceIndex;
    private long lastDebugSequenceKeyTime = -1L;

    private BackendApiClient backendApi;
    private AuthOverlay authOverlay;
    private boolean authOverlayVisible;
    private boolean pendingMapSelectionAfterAuth;
    private boolean startedFromNewGame;

    @Override
    public void create() {

        batch = new SpriteBatch();
        shapes = new ShapeRenderer();

        // Decorative overlay used only by Map 2.
        map1Overlay = new Texture("maps/map1.png");
        map1Overlay.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        map2Overlay = new Texture("maps/map2.png");
        map2Overlay.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        rackFont = FontFactory.get(22);
        map = new GameMap(new Map2()); //map 1 as default SEN

        worldCamera = new OrthographicCamera();
        worldViewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, worldCamera);
        worldCamera.position.set(WORLD_WIDTH / 2f, GameMap.WORLD_HEIGHT / 2f - RACK_HEIGHT / 2f, 0f);
        worldCamera.update();
        worldViewport.apply();
        batch.setProjectionMatrix(worldCamera.combined);
        shapes.setProjectionMatrix(worldCamera.combined);


        cannonTexture = new Texture("towers/cannon/cannon.png");
        cannonRotorTexture = new Texture("towers/cannonrotor/cannonrotor.png");
        mortarTexture = new Texture("towers/mortar/mortar.png");
        caesarShieldTexture = new Texture("towers/caesarshield/caesarshield.png");

        cannonballTexture = new Texture("projectiles/cannon/cannonball.png");
        rotorBulletTexture = new Texture("projectiles/cannonrotor/rotor_bullet.png");
        mortarRoundTexture = new Texture("projectiles/mortar/mortar_round.png");
        mortarFireFieldTexture = new Texture("projectiles/mortar_fields/mortar_field_fire.png");
        mortarIceFieldTexture = new Texture("projectiles/mortar_fields/mortar_field_ice.png");

        blastCrawlerTexture = new Texture("enemies/BlastCrawler.png");
        alpecaTexture = new Texture("enemies/Alpeca.png");
        faunTexture = new Texture("enemies/Faun.png");
        hoplitaiTexture = new Texture("enemies/Hoplitai.png");
        freddyTexture = new Texture("enemies/EthericNightmare-FreddyFazbear.png");
        girtablulluTexture = new Texture("enemies/Girtablullu-StagnantAberrant.png");
        shieldIconTexture = new Texture("icons/icon_shield.png");
        shieldIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        soundManager = new SoundManager(); //sfx

        backendApi = new BackendApiClient();
        authOverlay = new AuthOverlay(backendApi);

        splashIndicators = new SplashIndicatorManager();
        projectilePool = new ProjectilePool(
            splashIndicators,
            soundManager,
            mortarFireFieldTexture,
            mortarIceFieldTexture
        );

        towerFactory = new TowerFactory(
            projectilePool,
            cannonTexture,
            cannonballTexture,
            cannonRotorTexture,
            rotorBulletTexture,
            mortarTexture,
            mortarRoundTexture,
            caesarShieldTexture,
            splashIndicators,
            soundManager
        );

        enemyFactory = new EnemyFactory(
            blastCrawlerTexture,
            alpecaTexture,
            faunTexture,
            hoplitaiTexture,
            freddyTexture,
            girtablulluTexture,
            map.getWaypoints(),
            soundManager
        );

        waveManager = new WaveManager();
        enemyPool = new EnemyPool(enemyFactory);

        events = new GameEvents();

        events.add(event ->
            Gdx.app.log("GameEvent", event.getType().name())
        );

        gameInput = new InputAdapter() {


            @Override
            public boolean keyDown(int keycode) {

                // ESC: Cancel tower placement / movement.
                if (keycode == Input.Keys.ESCAPE) {
                    if (debugWindow != null && debugWindow.isOpen()) {
                        debugWindow.close();
                        debugSequenceIndex = 0;
                        lastDebugSequenceKeyTime = -1L;
                        return true;
                    }
                    if (!inMenu && !gameOver && !authOverlayVisible) {
                        openPauseMenu();
                    } else {
                        cancelPlacement();
                    }
                    return true;
                }

                if (debugWindow != null && debugWindow.isOpen() && keycode == Input.Keys.DOWN) {
                    debugWindow.close();
                    debugSequenceIndex = 0;
                    lastDebugSequenceKeyTime = -1L;
                    return true;
                }

                // Only process gameplay shortcuts during an active game.
                if (!inMenu && !gameOver && hud != null) {
                    if (debugWindow != null && !debugWindow.isOpen() && handleDebugSequence(keycode)) {
                        return true;
                    }

                    // R: Toggle autoplay.
                    if (keycode == Input.Keys.R) {
                        hud.toggleAutoplayFromKeyboard();
                        return true;
                    }

                    // E: Toggle speed, but never unpause the game.
                    if (keycode == Input.Keys.E) {
                        if (hud.getSpeedMultiplier() > 0f) {
                            hud.toggleSpeedFromKeyboard();
                        }
                        return true;
                    }

                    // Tower sidebar shortcuts.
                    // Only work when a placed tower is selected and gameplay
                    // is not currently in tower placement/movement mode.
                    if (selectedTower != null && state instanceof PlayingState) {

                        if (keycode == Input.Keys.A
                            || keycode == Input.Keys.D
                            || keycode == Input.Keys.W
                            || keycode == Input.Keys.S
                            || keycode == Input.Keys.Q) {

                            return hud.handleTowerSidebarShortcut(keycode);
                        }
                    }
                }

                // Number keys: Select towers.
                if (keycode == Input.Keys.NUM_1) {
                    onTowerButton(BuyTowerCommand.Kind.CANNON);
                    return true;
                }

                if (keycode == Input.Keys.NUM_2) {
                    onTowerButton(BuyTowerCommand.Kind.MORTAR);
                    return true;
                }

                if (keycode == Input.Keys.NUM_3) {
                    onTowerButton(BuyTowerCommand.Kind.CAESAR_SHIELD);
                    return true;
                }

                if (keycode == Input.Keys.NUM_4) {
                    onTowerButton(BuyTowerCommand.Kind.CANNON_ROTOR);
                    return true;
                }

                // Enemy spawning shortcuts are available only while the debug window is open.
                int[] spawnKeys = {
                    Input.Keys.Y,
                    Input.Keys.U,
                    Input.Keys.I,
                    Input.Keys.O,
                    Input.Keys.P,
                    Input.Keys.L
                };

                EnemyFactory.Type[] spawnTypes = {
                    EnemyFactory.Type.BLAST_CRAWLER,
                    EnemyFactory.Type.ALPECA,
                    EnemyFactory.Type.FAUN,
                    EnemyFactory.Type.HOPLITAI,
                    EnemyFactory.Type.FREDDY_FAZBEAR,
                    EnemyFactory.Type.GIRTABLULLU
                };

                if (debugWindow != null && debugWindow.isOpen()) {
                    for (int i = 0; i < spawnKeys.length; i++) {
                        if (keycode == spawnKeys[i]) {
                            spawnDebugEnemy(spawnTypes[i], debugWindow.getSelectedShieldHits());
                            return true;
                        }
                    }
                }

                // SPACE: Start wave / pause.
                if (keycode == Input.Keys.SPACE) {
                    if (!gameOver && waveManager.canStartNextWave(enemies)) {
                        startNextWave();
                        hud.bopPlayButtonFromKeyboard();
                    } else {
                        hud.togglePauseFromKeyboard();
                    }

                    return true;
                }

                return false;
            }


            @Override
            public boolean touchDown(
                int screenX,
                int screenY,
                int pointer,
                int button
            ) {

                updateMouse(screenX, screenY);

                if (button == Input.Buttons.RIGHT) {
                    cancelPlacement();
                    return true;
                }

                if (button == Input.Buttons.LEFT
                    && state instanceof PlacementState) {

                    if (previewEnemy) {

                        new SpawnEnemyCommand(
                            enemyPool,
                            enemies,
                            mouseWorld
                        ).execute();

                        events.publish(
                            new GameEvent(GameEvent.Type.ENEMY_SPAWNED)
                        );

                        cancelPlacement();

                    } else if (previewTower != null && placementValid) {

                        if (movingTower != null) {
                            movingTower.place(mouseWorld.x, mouseWorld.y);
                            movingTower = null;
                            movingTowerCost = 0;
                        } else {
                            int cost = previewTower.getPurchaseCost();

                            // Recheck immediately before committing the purchase.
                            if (denny < cost) {
                                hud.shakeTowerSelector(placingKind.name());
                                return true;
                            }

                            denny -= cost;
                            hud.onDennyChanged(denny);
                            new PlaceTowerCommand(previewTower, mouseWorld.x, mouseWorld.y, towers).execute();
                            events.publish(new GameEvent(GameEvent.Type.TOWER_PLACED));
                        }
                        previewTower = null;
                        cancelPlacement();
                    }

                    return true;
                }

                if (button == Input.Buttons.LEFT && state instanceof PlayingState) {
                    Tower hit = findTowerAt(mouseWorld);
                    selectPlacedTower(hit);
                    return hit != null;
                }
                return false;
            }

            @Override
            public boolean mouseMoved(int x, int y) {
                updateMouse(x, y);
                return true;
            }

            @Override
            public boolean touchDragged(int x, int y, int pointer) {
                updateMouse(x, y);
                return true;
            }
        };

        hud = new GameHUD(
            new FitViewport(WORLD_WIDTH, WORLD_HEIGHT),
            Arrays.asList(
                new GameHUD.TowerOption(BuyTowerCommand.Kind.CANNON.name(), "1: Cannon",
                    BuyTowerCommand.getCost(BuyTowerCommand.Kind.CANNON)),
                new GameHUD.TowerOption(BuyTowerCommand.Kind.MORTAR.name(), "2: Mortar",
                    BuyTowerCommand.getCost(BuyTowerCommand.Kind.MORTAR)),
                new GameHUD.TowerOption(BuyTowerCommand.Kind.CAESAR_SHIELD.name(), "3: Caesar\\nShield",
                    BuyTowerCommand.getCost(BuyTowerCommand.Kind.CAESAR_SHIELD)),
                new GameHUD.TowerOption(BuyTowerCommand.Kind.CANNON_ROTOR.name(), "4: Cannon\\nRotor",
                    BuyTowerCommand.getCost(BuyTowerCommand.Kind.CANNON_ROTOR))
            ),
            id -> {
                if (id == null) {
                    cancelPlacement();
                } else {
                    onTowerButton(BuyTowerCommand.Kind.valueOf(id));
                }
            },
            new TowerSidebar.ActionsListener() {
                @Override public void onMove(Tower tower) {
                    if (tower == null || !towers.contains(tower)) return;
                    int moveCost = waveManager.isWaveActive() ? tower.getRelocationCost() : 0;
                    if (denny < moveCost) {
                        Gdx.app.log("TowerSidebar", "Not enough Denny to move this tower.");
                        return;
                    }
                    movingTowerCost = moveCost;
                    denny -= moveCost;
                    hud.onDennyChanged(denny);
                    movingTower = tower;
                    movingOriginalPosition.set(tower.getPosition());
                    previewTower = tower;
                    selectedTower = null;
                    tower.setSelected(false);
                    hud.clearSelection();
                    setState(new PlacementState(tower));
                }

                @Override public int getMoveCost(Tower tower) {
                    return tower != null && waveManager.isWaveActive() ? tower.getRelocationCost() : 0;
                }

                @Override public void onSell(Tower tower) {
                    if (tower == null) return;
                    if (!towers.remove(tower)) return;
                    tower.cancelPendingAttacks();

                    int refund = tower.getSellRefund();
                    denny += refund;
                    hud.onDennyChanged(denny);
                    hud.showDennyPopup(
                        tower.getPosition().x,
                        tower.getPosition().y + 24f,
                        refund
                    );

                    if (selectedTower == tower) selectedTower = null;
                    hud.clearSelection();
                }

                @Override public void onUpgrade(Tower tower, String element) {
                    if (tower == null || tower.hasUpgrade() || element == null) return;
                    int cost = tower.getUpgradeCost(element);
                    if (denny < cost) return;
                    denny -= cost;
                    tower.setUpgrade(element, cost);
                    hud.onDennyChanged(denny);
                    hud.showTowerSidebar(tower);
                }

                @Override public void onPriorityChanged(Tower tower) { }
            }
        );

        hud.onBaseHpChanged(baseHp, MAX_BASE_HP);
        hud.onDennyChanged(denny);
        hud.setWaveControls(this::startNextWave);
        debugWindow = new DebugWindow(
            new FitViewport(WORLD_WIDTH, WORLD_HEIGHT),
            new DebugWindow.Actions() {
                @Override public void giveDenny() {
                    denny += 1000;
                    hud.onDennyChanged(denny);
                }

                @Override public void addWave() {
                    if (waveManager.debugIncrementWave()) {
                        hud.updateBottomBar(waveManager.isWaveActive(), waveManager.getWave());
                    }
                }

                @Override public void killAllEnemies() {
                    for (Enemy enemy : enemies) enemy.damage(Float.MAX_VALUE);
                    removeInactiveEnemies();
                }

                @Override public void spawnEnemy(EnemyFactory.Type type, int shieldHits) {
                    spawnDebugEnemy(type, shieldHits);
                }
            }
        );
        // Combined animated main menu + map selection screen.
        menu = new MainMenu(mapId -> {
            selectMap(mapId);
            musicManager.stopMainMenuMusic();
            musicManager.playIntermissionMusic(0);
            inMenu = false;
            waveManager.start();
            hud.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            Gdx.input.setInputProcessor(new InputMultiplexer(
                debugWindow.getStage(),
                hud.getStage(),
                gameInput
            ));
        });
        menu.setMenuListener(new MainMenu.MenuListener() {
            @Override public void onNewGame() {
                startedFromNewGame = true;
                menu.beginMapSelection();
            }

            @Override public void onContinue() {
                startedFromNewGame = false;
                if (!backendApi.ping()) {
                    showServerError();
                    return;
                }
                showAuth(AuthOverlay.Mode.LOGIN, true, () -> menu.beginMapSelection());
            }

            @Override public void onRegister() {
                openMenuAuth(AuthOverlay.Mode.REGISTER);
            }

            @Override public void onLogin() {
                openMenuAuth(AuthOverlay.Mode.LOGIN);
            }
        });
        menu.setLeaderboardDataSource((callback) -> backendApi.fetchLeaderboard(8, new BackendApiClient.ResultHandler<>() {
            @Override public void onSuccess(java.util.List<BackendApiClient.LeaderboardRow> value) {
                callback.onLoaded(value, null);
            }

            @Override public void onError(com.etherealtowerdefense.game.network.ApiException error) {
                callback.onLoaded(java.util.Collections.emptyList(), "Server is unreachable.");
            }
        }));
        pauseMenu = new PauseMenuOverlay(new PauseMenuOverlay.Actions() {
            @Override public void onResume() {
                resumeFromPauseMenu();
            }

            @Override public void onMainMenu() {
                pauseMenu.close();
                returnToMainMenu();
            }

            @Override public void onQuit() {
                Gdx.app.exit();
            }
        });
        Gdx.input.setInputProcessor(menu.getInputProcessor());

        // Initialize the systems and start the music.
        musicManager = new MusicManager();
        musicManager.playMainMenuMusic();
    }

    private void startNextWave() {
        if (waveManager.startNextWave(enemies)) {
            Gdx.app.log("WaveManager", "Started wave " + waveManager.getWave());
            musicManager.playWaveMusic(waveManager.getWave());
        }
    }

    private boolean handleDebugSequence(int keycode) {
        long now = TimeUtils.millis();
        if (lastDebugSequenceKeyTime >= 0L && now - lastDebugSequenceKeyTime > 1000L) {
            debugSequenceIndex = 0;
        }

        if (keycode == DEBUG_SEQUENCE[debugSequenceIndex]) {
            debugSequenceIndex++;
            lastDebugSequenceKeyTime = now;
            if (debugSequenceIndex == DEBUG_SEQUENCE.length) {
                debugSequenceIndex = 0;
                lastDebugSequenceKeyTime = -1L;
                debugWindow.open();
            }
            return true;
        }

        debugSequenceIndex = keycode == DEBUG_SEQUENCE[0] ? 1 : 0;
        lastDebugSequenceKeyTime = debugSequenceIndex == 1 ? now : -1L;
        return false;
    }

    private void spawnDebugEnemy(EnemyFactory.Type type, int shieldHits) {
        new SpawnEnemyCommand(enemyPool, enemies, type, shieldHits).execute();
        events.publish(new GameEvent(GameEvent.Type.ENEMY_SPAWNED));
    }

    private void clearGameplayResidue() {
        for (Tower tower : towers) tower.cancelPendingAttacks();
        if (previewTower != null && !towers.contains(previewTower)) {
            previewTower.cancelPendingAttacks();
        }
        if (enemyPool != null) {
            for (Enemy enemy : enemies) enemyPool.free(enemy);
        }
        enemies.clear();
        towers.clear();
        if (projectilePool != null) projectilePool.clearActiveEffects();
        if (splashIndicators != null) splashIndicators.clear();
        if (hud != null) hud.clearTransientPopups();
        if (selectedTower != null) selectedTower.setSelected(false);
        selectedTower = null;
        previewTower = null;
        previewEnemy = false;
        movingTower = null;
        movingTowerCost = 0;
        placingKind = null;
        bossExplosionTimer = 0f;
        bossExplosionPosition.setZero();
        wasWaveActive = false;
    }

    // Pilih MAp
    private void selectMap(int mapId) {

        clearGameplayResidue();
        currentMapId = mapId;

        map = new GameMap(mapId == 2 ? new Map2() : new Map1());
        baseHp = MAX_BASE_HP;
        denny = 1000;
        waveManager = new WaveManager();
        if (hud != null) hud.resetPlaybackControls();

        // Rebuild the factory and pool against the newly selected map's waypoint list.
        enemyFactory = new EnemyFactory(blastCrawlerTexture, alpecaTexture, faunTexture, hoplitaiTexture, freddyTexture, girtablulluTexture, map.getWaypoints(), soundManager);
        enemyPool = new EnemyPool(enemyFactory);
        if (hud != null) {
            hud.onBaseHpChanged(baseHp, MAX_BASE_HP);
            hud.onDennyChanged(denny);
            hud.clearSelection();
        }
    }

    // tower selector
    private void selectTower(BuyTowerCommand.Kind kind) {
        int cost = BuyTowerCommand.getCost(kind);
        if (denny < cost) {
            hud.shakeTowerSelector(kind.name());
            return;
        }

        if (selectedTower != null) selectedTower.setSelected(false);
        selectedTower = null;
        hud.clearSelection();
        hud.setSelectedTower(kind.name());
        placingKind = kind;

        new BuyTowerCommand(
            kind,
            towerFactory,
            tower -> {
                previewTower = tower;
                previewEnemy = false;

                setState(new PlacementState(tower));
            }
        ).execute();
    }

    private Tower findTowerAt(Vector2 point) {
        Tower closest = null;
        float best = Float.MAX_VALUE;
        for (Tower tower : towers) {
            float distance = point.dst2(tower.getPosition());
            float radius = tower.getCollisionRadius() + 24f;
            if (distance <= radius * radius && distance < best) {
                closest = tower;
                best = distance;
            }
        }
        return closest;
    }

    private void selectPlacedTower(Tower tower) {
        if (selectedTower != null) selectedTower.setSelected(false);
        selectedTower = tower;
        if (selectedTower == null) hud.clearSelection();
        else {
            selectedTower.setSelected(true);
            hud.showTowerSidebar(selectedTower);
        }
    }

    private void drawSelectedTowerRange() {
        if (selectedTower == null) return;
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(1f, 1f, 1f, 0.22f);
        shapes.circle(selectedTower.getPosition().x, selectedTower.getPosition().y,
            selectedTower.getRange(), 96);
        float deadzone = selectedTower.getStrategy().getDeadzoneRadius();
        if (deadzone > 0f) {
            shapes.setColor(1f, 1f, 1f, 0.12f);
            shapes.circle(selectedTower.getPosition().x, selectedTower.getPosition().y, deadzone, 64);
        }
        shapes.end();
    }

    private void onTowerButton(BuyTowerCommand.Kind kind) {
        if (state instanceof PlacementState && kind == placingKind) {
            cancelPlacement();
        } else {
            selectTower(kind);
        }
    }

    private void setState(GameState next) {
        state.exit();
        state = next;
        state.enter();
    }

    private void cancelPlacement() {
        if (movingTower != null) {
            movingTower.place(movingOriginalPosition.x, movingOriginalPosition.y);
            denny += movingTowerCost;
            if (movingTowerCost > 0) hud.onDennyChanged(denny);
        }
        if (selectedTower != null) selectedTower.setSelected(false);
        selectedTower = null;
        previewTower = null;
        previewEnemy = false;
        movingTower = null;
        movingTowerCost = 0;
        hud.clearSelection();
        placingKind = null;

        if (state instanceof PlacementState) {
            setState(new PlayingState());
        }
    }

    private void damageBase(int amount) {
        if (gameOver) return;
        baseHp = Math.max(0, baseHp - amount);
        hud.onBaseHpChanged(baseHp, MAX_BASE_HP);
        if (baseHp == 0) beginGameOver();
    }

    private void beginGameOver() {
        if (gameOver) return;
        gameOver = true;
        debugWindow.close();
        for (Tower tower : towers) {
            tower.cancelPendingAttacks();
        }
        cancelPlacement();
        if (selectedTower != null) selectedTower.setSelected(false);
        selectedTower = null;
        hud.clearSelection();
        submitHighscoreToBackend();
        gameOverScreen = new GameOverScreen(
            this::onGameOverRestart,
            this::returnToMainMenu
        );
        Gdx.input.setInputProcessor(gameOverScreen.getStage());
    }

    private void restartCurrentGame() {
        debugWindow.close();
        if (gameOverScreen != null) {
            gameOverScreen.dispose();
            gameOverScreen = null;
        }
        gameOver = false;
        clearGameplayResidue();
        baseHp = MAX_BASE_HP;
        denny = 1000;
        waveManager = new WaveManager();
        waveManager.start();
        enemyPool = new EnemyPool(enemyFactory);
        wasWaveActive = false;
        hud.resetPlaybackControls();
        hud.onBaseHpChanged(baseHp, MAX_BASE_HP);
        hud.onDennyChanged(denny);
        hud.clearSelection();
        setState(new PlayingState());
        Gdx.input.setInputProcessor(new InputMultiplexer(hud.getStage(), gameInput));
        musicManager.endWaveMusic(0);
    }

    private void returnToMainMenu() {
        if (pauseMenu != null) pauseMenu.close();
        if (state instanceof PausedState) {
            setState(pausedGameplayState == null ? new PlayingState() : pausedGameplayState);
        }
        pausedGameplayState = null;
        clearGameplayResidue();
        debugWindow.close();
        if (gameOverScreen != null) {
            gameOverScreen.dispose();
            gameOverScreen = null;
        }
        gameOver = false;
        inMenu = true;
        menu.resetToMainMenu();
        menu.requestLeaderboardRefresh();
        musicManager.playMainMenuMusic();
        Gdx.input.setInputProcessor(menu.getInputProcessor());
    }

    private void openPauseMenu() {
        if (pauseMenu == null || pauseMenu.isOpen() || inMenu || gameOver || authOverlayVisible) return;
        if (state instanceof PlacementState) cancelPlacement();
        pausedGameplayState = state;
        setState(new PausedState());
        pauseMenu.open();
        Gdx.input.setInputProcessor(pauseMenu);
    }

    private void resumeFromPauseMenu() {
        if (pauseMenu == null || !pauseMenu.isOpen()) return;
        pauseMenu.close();
        setState(pausedGameplayState == null ? new PlayingState() : pausedGameplayState);
        pausedGameplayState = null;
        Gdx.input.setInputProcessor(new InputMultiplexer(
            debugWindow.getStage(),
            hud.getStage(),
            gameInput
        ));
    }

    private void rewardKill(Enemy e) {
        int reward = rewardFor(e);
        denny += reward;
        hud.onDennyChanged(denny);
        hud.showDennyPopup(e.getPosition().x, e.getPosition().y + 24f, reward);
        soundManager.playDennyGet(); //sfx
    }

    private int rewardFor(Enemy e) {
        return e.getDennyReward();
    }

    private void updateMouse(int sx, int sy) {
        // Convert screen coordinates to world coordinates.
        Vector3 world = new Vector3(sx, sy, 0f);
        worldViewport.unproject(world);
        mouseWorld.set(world.x, world.y); // Store the mouse position in game-world coordinates.
        updatePlacementValidity();
    }

    private void updatePlacementValidity() {

        if (previewTower == null) {
            placementValid = false;
            return;
        }

        float r = previewTower.getCollisionRadius();

        placementValid = mouseWorld.x >= r && mouseWorld.y >= r && mouseWorld.x <= GameMap.WORLD_WIDTH - r && mouseWorld.y <= GameMap.WORLD_HEIGHT - r && !map.intersectsPath(mouseWorld.x, mouseWorld.y, r);

        if (placementValid) {

            for (Tower t : towers) {
                if (t == movingTower) continue;

                if (t.getPosition().dst(mouseWorld) < r + t.getCollisionRadius()) {
                    placementValid = false;
                    break;
                }
            }
        }
    }

    // game loop

    @Override
    public void render() {

        if (inMenu) {
            menu.render(Gdx.graphics.getDeltaTime());
            if (authOverlayVisible && authOverlay != null) {
                authOverlay.getStage().act(Gdx.graphics.getDeltaTime());
                authOverlay.getStage().draw();
            }
            return;
        }

        // Display the map selection screen.
        float frameDelta = Math.min(Gdx.graphics.getDeltaTime(), 0.033f);
        float delta = frameDelta * hud.getSpeedMultiplier();

        // Music and HUD remain responsive even while gameplay is paused.
        musicManager.update(frameDelta);

        if (!(state instanceof PausedState)) {
            bossExplosionTimer = Math.max(0f, bossExplosionTimer - delta);
        }

        ScreenUtils.clear(0.12f, 0.17f, 0.14f, 1);

        if (!gameOver && hud.getSpeedMultiplier() > 0f
            && (state instanceof PlayingState || state instanceof PlacementState)) {

            for (Tower t : towers) {
                t.setStunned(false);
            }

            if (!gameOver) waveManager.update(delta, enemies, enemyPool);

            // Check the current wave state and detect when it ends before saving it for the next frame.
            boolean waveActive = waveManager.isWaveActive();

            if (wasWaveActive && !waveActive) {
                musicManager.endWaveMusic(waveManager.getWave());
            }

            wasWaveActive = waveActive;

            // Autoplay immediately starts the next wave once the field is clear.
            if (hud.isAutoplayEnabled() && waveManager.canStartNextWave(enemies)) {
                startNextWave();
            }
            hud.updateBottomBar(waveManager.isWaveActive(), waveManager.getWave());

            for (Enemy e : enemies) {
                e.update(delta);
                e.applyTowerEffects(towers);
            }

            for (Tower t : towers) {
                if (t == movingTower) continue;

                t.update(delta, enemies);
            }
            projectilePool.update(delta, enemies);
            splashIndicators.update(delta);
            removeInactiveEnemies();
        }

        worldViewport.apply();
        batch.setProjectionMatrix(worldCamera.combined);
        shapes.setProjectionMatrix(worldCamera.combined);
        drawMap();

        // Keep the rack's single background panel; the duplicate per-slot squares were removed.
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.34f, 0.37f, 0.42f, 1f);
        shapes.rect(0f, -RACK_HEIGHT, WORLD_WIDTH, RACK_HEIGHT);
        shapes.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        drawSelectedTowerRange();
        batch.begin();


        // Display placeholder HP and money.
        //rackFont.setColor(Color.WHITE);

        //rackFont.draw(batch, "Base HP: 100", 25, GameMap.WORLD_HEIGHT - 18);
        //rackFont.draw(batch, "Money: $ 1000", 25, GameMap.WORLD_HEIGHT - 53);

        // Display the wave placeholder in the upper-right corner.

        // Tower selection labels are rendered by the HUD buttons.

        //cannon renders first so it goes below towers epicly
        projectilePool.drawMortarFields(batch);
        projectilePool.drawCannonProjectiles(batch);

        // 1. Towers: lowest rendering priority
        for (Tower t : towers) {
            if (t == movingTower) continue;

            t.draw(batch);
        }

// 2. Regular enemies
        for (Enemy e : enemies) {
            if (!(e instanceof Girtablullu) && !(e instanceof FreddyFazbear)) {
                e.draw(batch);
            }
        }

// 3. Freddy Fazbear
        for (Enemy e : enemies) {
            if (e instanceof FreddyFazbear) {
                e.draw(batch);
            }
        }

// 4. Girtablullu: highest rendering priority
        for (Enemy e : enemies) {
            if (e instanceof Girtablullu) {
                e.draw(batch);
            }
        }

        projectilePool.drawMortarProjectiles(batch);

        // placement ghooost
        if (state instanceof PlacementState) {

            if (previewTower != null) {

                previewTower.place(mouseWorld.x, mouseWorld.y);
                previewTower.setRotation(0f);

                batch.setColor(1, 1, 1, 0.48f);
                previewTower.draw(batch);
                batch.setColor(Color.WHITE);

            } else if (previewEnemy) {

                batch.setColor(1, 1, 1, 0.45f);

                batch.draw(
                    blastCrawlerTexture,
                    mouseWorld.x - 22,
                    mouseWorld.y - 22,
                    44,
                    44
                );

                batch.setColor(Color.WHITE);
            }
        }

        batch.end();

        drawEnemyEffects();
        drawPlacementFeedback();

        List<Vector2> basePath = map.getWaypoints();
        Vector2 basePosition = basePath.isEmpty() ? new Vector2() : basePath.get(basePath.size() - 1);
        hud.updateBossHealthBars(enemies, basePosition);
        hud.render(frameDelta);
        debugWindow.render(frameDelta);
        if (gameOver && gameOverScreen != null) gameOverScreen.render(delta);
        if (authOverlayVisible && authOverlay != null) {
            authOverlay.getStage().act(frameDelta);
            authOverlay.getStage().draw();
        }
        if (pauseMenu != null && pauseMenu.isOpen()) pauseMenu.render(frameDelta);
    }

    private void removeInactiveEnemies() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (!e.isActive()) {
                if (e.getHealth() > 0) {
                    if (e instanceof com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu
                        && ((com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu) e).hasDisappeared()) {
                        // Timer hit 0: just vanish, nothing else happens.
                    } else {
                        damageBase(e.getBaseDamage());
                        events.publish(new GameEvent(GameEvent.Type.ENEMY_ESCAPED));
                    }
                } else {
                    events.publish(new GameEvent(GameEvent.Type.ENEMY_DEFEATED));
                    rewardKill(e);
                    if (e instanceof com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu) {
                        com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu boss =
                            (com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu) e;
                        if (boss.wasKilledDuringShield()) {
                            bossExplosionPosition.set(e.getPosition());
                            bossExplosionTimer = BOSS_EXPLOSION_DURATION;
                            // Apply the 200-damage blast ONLY to other enemies in range (never to the base).
                            for (Enemy other : enemies) {
                                if (other != e && other.isActive() && other.getPosition().dst(e.getPosition()) <= boss.EXPLOSION_RADIUS) {
                                    other.damage(boss.EXPLOSION_DAMAGE);
                                }
                            }
                        }
                    }
                    if (e instanceof FreddyFazbear && enemyPool != null) {
                        for (int delay = 0; delay < 3; delay++) {
                            Freddle freddle = (Freddle) enemyPool.obtain(EnemyFactory.Type.FREDDLE);
                            freddle.setPositionAndPathProgressFrom(e);
                            freddle.setActivationDelay(delay);
                            enemies.add(freddle);
                        }
                    } else if (e instanceof Freddle) {
                        splashIndicators.spawn(
                            e.getPosition(),
                            Freddle.EXPLOSION_RADIUS,
                            FREDDLE_EXPLOSION_COLOR
                        );
                        ((Freddle) e).stunNearbyTowers(towers);
                    }
                }
                enemies.remove(i);
                if (enemyPool != null) enemyPool.free(e);
            }
        }
    }

    private void drawMap() {

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.055f, 0.075f, 0.09f, 1f);
        shapes.rect(GameMap.WORLD_WIDTH, -RACK_HEIGHT, WORLD_WIDTH - GameMap.WORLD_WIDTH, WORLD_HEIGHT);

        for (int y = 0; y < GameMap.HEIGHT; y++) {

            for (int x = 0; x < GameMap.WIDTH; x++) {

                if (map.getTile(x, y) == 1) {
                    shapes.setColor(0.62f, 0.43f, 0.25f, 1);
                } else {
                    shapes.setColor(0.20f, 0.43f, 0.25f, 1);
                }

                shapes.rect(x * 40, (17 - y) * 40, 40, 40);
            }
        }

        shapes.end();
        //gambar outline pathnya SEN
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.35f, 0.22f, 0.12f, 1f);

        for (int  y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                if(map. getTile(x, y) != 1)  {
                    continue;
                }

                float px = x * GameMap.TILE_SIZE;
                float py = (GameMap.HEIGHT - 1 - y) * GameMap.TILE_SIZE;
                float size = GameMap.TILE_SIZE;

                if(map.getTile(x, y - 1) != 1) {
                    shapes.line(px, py + size, px +size, py + size);
                }
            }
        }
        shapes.end();

        // Map 2 decorative overlay. Drawn over the floor and underneath all
        // gameplay entities/UI. It does not affect tiles, paths, or collision.
        if (currentMapId == 1 && map1Overlay != null) {
            batch.begin();
            batch.setColor(Color.WHITE);
            batch.draw(map1Overlay, 0f, 0f, 1600f, 720f);
            batch.end();
        }

        if (currentMapId == 2 && map2Overlay != null) {
            batch.begin();
            batch.setColor(Color.WHITE);
            batch.draw(map2Overlay, 0f, 0f, 1600f, 720f);
            batch.end();
        }
    }

    private void drawEnemyEffects() {
        shapes.begin(ShapeRenderer.ShapeType.Line);
        for (Enemy enemy : enemies) enemy.drawEffect(shapes);
        shapes.end();

        batch.begin();
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) continue;
            boolean girtablulluShield = enemy instanceof Girtablullu
                && ((Girtablullu) enemy).isShieldActive();
            int shieldCount = enemy.getShieldHits();
            if (!girtablulluShield && shieldCount <= 0) continue;

            float iconSize = girtablulluShield ? 32f : 22f;
            float centerX = enemy.getPosition().x;
            float iconY = enemy.getPosition().y + enemy.getRenderHeight() / 2f + 8f;
            if (shieldCount > 1) {
                rackFont.setColor(Color.WHITE);
                shieldCountLayout.setText(rackFont, shieldCount + "x");
                float gap = 3f;
                float groupWidth = shieldCountLayout.width + gap + iconSize;
                float groupX = centerX - groupWidth / 2f;
                float textY = iconY + (iconSize + shieldCountLayout.height) / 2f;
                rackFont.draw(batch, shieldCountLayout, groupX, textY);
                batch.draw(shieldIconTexture, groupX + shieldCountLayout.width + gap,
                    iconY, iconSize, iconSize);
            } else {
                batch.draw(shieldIconTexture, centerX - iconSize / 2f, iconY, iconSize, iconSize);
            }
        }

        if (bossExplosionTimer > 0f) {
            float progress = 1f - bossExplosionTimer / BOSS_EXPLOSION_DURATION;
            float size = 24f + (Girtablullu.EXPLOSION_RADIUS * 2f - 24f) * progress;
            batch.setColor(1f, 1f, 1f, 1f - progress);
            batch.draw(mortarFireFieldTexture,
                bossExplosionPosition.x - size / 2f,
                bossExplosionPosition.y - size / 2f,
                size, size);
        }
        batch.setColor(Color.WHITE);
        rackFont.setColor(Color.WHITE);
        batch.end();
    }

    // placement thing ghost oooo

    private void drawPlacementFeedback() {

        if (state instanceof PlacementState && previewTower != null) {

            shapes.begin(ShapeRenderer.ShapeType.Line);

            shapes.setColor(
                placementValid
                    ? new Color(0.25f, 0.95f, 0.45f, 0.8f)
                    : new Color(1f, 0.2f, 0.2f, 0.85f)
            );

            shapes.circle(
                mouseWorld.x,
                mouseWorld.y,
                previewTower.getRange(),
                72
            );

            shapes.circle(
                mouseWorld.x,
                mouseWorld.y,
                previewTower.getCollisionRadius(),
                48
            );

            float deadzone = previewTower.getStrategy().getDeadzoneRadius();

            if (deadzone > 0f) {

                shapes.setColor(new Color(1f, 0.65f, 0.15f, 0.9f));

                shapes.circle(
                    mouseWorld.x,
                    mouseWorld.y,
                    deadzone,
                    48
                );
            }

            shapes.end();
        }

        // Shared splash indicators (Mortar, Caesar Shield, and future splash towers).
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        splashIndicators.draw(shapes);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // window stuff


    private void showAuth(AuthOverlay.Mode mode, boolean allowCancel, Runnable onSuccess) {
        authOverlay.setMode(mode);
        authOverlay.setCallbacks(() -> {
            hideAuthOverlay();
            if (onSuccess != null) onSuccess.run();
        }, allowCancel ? this::hideAuthOverlay : null);
        authOverlay.show();
        authOverlayVisible = true;
        if (gameOver && gameOverScreen != null) {
            Gdx.input.setInputProcessor(new InputMultiplexer(authOverlay.getStage(), gameOverScreen.getStage()));
        } else if (inMenu) {
            Gdx.input.setInputProcessor(new InputMultiplexer(authOverlay.getStage(), menu.getInputProcessor()));
        } else {
            Gdx.input.setInputProcessor(authOverlay.getStage());
        }
    }

    private void hideAuthOverlay() {
        authOverlayVisible = false;
        if (gameOver && gameOverScreen != null) {
            Gdx.input.setInputProcessor(gameOverScreen.getStage());
        } else if (inMenu) {
            menu.setLeaderboardVisible(true);
            menu.requestLeaderboardRefresh();
            Gdx.input.setInputProcessor(menu.getInputProcessor());
        } else if (hud != null) {
            Gdx.input.setInputProcessor(new InputMultiplexer(hud.getStage(), gameInput));
        }
    }

    private void openMenuAuth(AuthOverlay.Mode mode) {
        Runnable onLoggedIn = () -> {
            menu.setLeaderboardVisible(true);
            menu.requestLeaderboardRefresh();
        };
        if (!backendApi.ping()) {
            showAuth(mode, true, onLoggedIn);
            authOverlay.setStatusMessage("Server failed to respond, continue in offline mode.");
            return;
        }
        showAuth(mode, true, onLoggedIn);
    }

    private void showServerError() {
        showAuth(AuthOverlay.Mode.LOGIN, true, () -> menu.beginMapSelection());
        authOverlay.setStatusMessage("Server failed to respond.");
    }

    private void onGameOverRestart() {
        if (!SessionManager.get().isLoggedIn()) {
            if (!backendApi.ping()) {
            }
            showAuth(AuthOverlay.Mode.REGISTER, true, this::restartCurrentGame);
            return;
        }
        restartCurrentGame();
    }

    private void submitHighscoreToBackend() {
        if (!SessionManager.get().isLoggedIn()) return;
        int wave = waveManager.getWave();
        int score = wave;
        backendApi.submitScore(SessionManager.get().getToken(), score, wave, new BackendApiClient.ResultHandler<>() {
            @Override public void onSuccess(BackendApiClient.ScorePayload value) {
                SessionManager.get().updatePersonalBest(value.bestScore(), value.bestWave(), value.rank());
            }

            @Override public void onError(com.etherealtowerdefense.game.network.ApiException error) {
                Gdx.app.log("Backend", "Failed to connect to server: " + error.getMessage());
            }
        });
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        if (worldViewport != null) {
            worldViewport.update(width, height, true);
            worldCamera.position.set(WORLD_WIDTH / 2f, GameMap.WORLD_HEIGHT / 2f - RACK_HEIGHT / 2f, 0f);
            worldCamera.update();
            batch.setProjectionMatrix(worldCamera.combined);
            shapes.setProjectionMatrix(worldCamera.combined);
        }
        if (hud != null) hud.resize(width, height);
        if (debugWindow != null) debugWindow.resize(width, height);
        if (menu != null) menu.resize(width, height);
        if (authOverlay != null) authOverlay.getStage().getViewport().update(width, height, true);
        if (gameOverScreen != null) gameOverScreen.resize(width, height);
        if (pauseMenu != null) pauseMenu.resize(width, height);
    }

    @Override
    public void dispose() {

        if (authOverlay != null) authOverlay.dispose();
        for (Tower tower : towers) {
            tower.cancelPendingAttacks();
        }

        menu.dispose();
        hud.dispose();
        if (debugWindow != null) debugWindow.dispose();
        if (gameOverScreen != null) gameOverScreen.dispose();
        if (pauseMenu != null) pauseMenu.dispose();

        batch.dispose();
        shapes.dispose();

        if (map1Overlay != null) {
            map1Overlay.dispose();
        }

        if (map2Overlay != null) {
            map2Overlay.dispose();
        }

        if (towerFactory != null) towerFactory.dispose();

        cannonTexture.dispose();
        cannonRotorTexture.dispose();
        mortarTexture.dispose();
        caesarShieldTexture.dispose();

        cannonballTexture.dispose();
        rotorBulletTexture.dispose();
        mortarRoundTexture.dispose();
        mortarFireFieldTexture.dispose();
        mortarIceFieldTexture.dispose();
        shieldIconTexture.dispose();

        blastCrawlerTexture.dispose();
        alpecaTexture.dispose();
        faunTexture.dispose();
        hoplitaiTexture.dispose();
        freddyTexture.dispose();

        FontFactory.dispose();

        // Melepaskan resource musik SEN
        if (musicManager != null) {
            musicManager.dispose();
        }

        //sfx
        if (soundManager != null) {
            soundManager.dispose();
        }
    }
}
