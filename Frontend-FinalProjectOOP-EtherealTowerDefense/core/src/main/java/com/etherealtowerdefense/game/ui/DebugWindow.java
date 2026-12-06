package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etherealtowerdefense.game.factories.EnemyFactory;
import com.etherealtowerdefense.game.factories.FontFactory;

import java.util.ArrayList;
import java.util.List;

public class DebugWindow implements Disposable {
    public interface Actions {
        void giveDenny();
        void addWave();
        void killAllEnemies();
        void spawnEnemy(EnemyFactory.Type type, int shieldHits);
    }

    private static final float WINDOW_WIDTH = 500f;
    private static final float WINDOW_HEIGHT = 280f;
    private static final float HEADER_HEIGHT = 42f;
    private static final String[] SHIELD_OPTIONS = {
        "No Shield", "1x Shield", "2x Shield", "3x Shield", "4x Shield", "5x Shield"
    };

    private final Stage stage;
    private final Table window;
    private final Texture backgroundTexture;
    private int selectedShieldHits;
    private boolean open;

    public DebugWindow(Viewport viewport, Actions actions) {
        stage = new Stage(viewport);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        TextureRegionDrawable white = new TextureRegionDrawable(new TextureRegion(backgroundTexture));
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = FontFactory.get(18);
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = white.tint(new Color(0.2f, 0.25f, 0.34f, 1f));
        buttonStyle.over = white.tint(new Color(0.29f, 0.36f, 0.48f, 1f));
        buttonStyle.down = white.tint(new Color(0.12f, 0.16f, 0.23f, 1f));

        window = new Table();
        window.setBackground(white.tint(new Color(0.08f, 0.1f, 0.14f, 0.98f)));
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setPosition(
            (viewport.getWorldWidth() - WINDOW_WIDTH) / 2f,
            (viewport.getWorldHeight() - WINDOW_HEIGHT) / 2f
        );

        Table header = new Table();
        header.setBackground(white.tint(new Color(0.13f, 0.17f, 0.23f, 1f)));
        Label title = new Label(
            "Debug",
            new Label.LabelStyle(FontFactory.get(26), Color.WHITE)
        );
        TextButton closeButton = new TextButton("X", buttonStyle);
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                close();
            }
        });
        header.add(title).expandX().fillX().left().padLeft(10f);
        header.add(closeButton).size(34f, 30f).right().padRight(6f);
        header.addListener(new InputListener() {
            private float lastStageX;
            private float lastStageY;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button != Input.Buttons.LEFT || event.getTarget() == closeButton) return false;
                lastStageX = event.getStageX();
                lastStageY = event.getStageY();
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                float nextX = window.getX() + event.getStageX() - lastStageX;
                float nextY = window.getY() + event.getStageY() - lastStageY;
                window.setPosition(
                    MathUtils.clamp(nextX, 0f, stage.getViewport().getWorldWidth() - window.getWidth()),
                    MathUtils.clamp(nextY, 0f, stage.getViewport().getWorldHeight() - window.getHeight())
                );
                lastStageX = event.getStageX();
                lastStageY = event.getStageY();
            }
        });

        window.add(header).growX().height(HEADER_HEIGHT).pad(8f, 8f, 0f, 8f).row();

        Table buttons = new Table();
        List<ButtonAction> buttonActions = new ArrayList<>();
        buttonActions.add(new ButtonAction("Give 1000 Dennies", actions::giveDenny));
        buttonActions.add(new ButtonAction("Add +1 wave", actions::addWave));
        buttonActions.add(new ButtonAction("Kill all enemies", actions::killAllEnemies));
        for (EnemyFactory.Type type : EnemyFactory.Type.values()) {
            buttonActions.add(new ButtonAction(
                "Spawn " + type.name().replace('_', ' '),
                () -> actions.spawnEnemy(type, selectedShieldHits)
            ));
        }

        for (int i = 0; i < buttonActions.size(); i++) {
            ButtonAction buttonAction = buttonActions.get(i);
            TextButton button = new TextButton(buttonAction.label, buttonStyle);
            button.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                    buttonAction.action.run();
                }
            });
            buttons.add(button).growX().height(42f).pad(4f);
            if (i % 2 == 1) buttons.row();
        }
        if (buttonActions.size() % 2 != 0) buttons.add().growX().pad(4f);

        ScrollPane scrollPane = new ScrollPane(buttons);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        window.add(scrollPane).grow().pad(8f).row();

        Table shieldSelector = new Table();
        shieldSelector.add(new Label(
            "Spawn Shield",
            new Label.LabelStyle(FontFactory.get(18), Color.WHITE)
        )).expandX().left().padLeft(8f);
        TextButton previousShield = new TextButton("<", buttonStyle);
        TextButton selectedShield = new TextButton(SHIELD_OPTIONS[selectedShieldHits], buttonStyle);
        TextButton nextShield = new TextButton(">", buttonStyle);
        previousShield.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                selectedShieldHits = Math.max(0, selectedShieldHits - 1);
                selectedShield.setText(SHIELD_OPTIONS[selectedShieldHits]);
            }
        });
        nextShield.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                selectedShieldHits = Math.min(SHIELD_OPTIONS.length - 1, selectedShieldHits + 1);
                selectedShield.setText(SHIELD_OPTIONS[selectedShieldHits]);
            }
        });
        shieldSelector.add(previousShield).size(34f, 30f).padLeft(4f);
        shieldSelector.add(selectedShield).width(125f).height(30f).padLeft(4f).padRight(4f);
        shieldSelector.add(nextShield).size(34f, 30f).padRight(4f);
        window.add(shieldSelector).growX().height(42f).pad(8f);

        stage.addActor(window);
        close();
    }

    public Stage getStage() {
        return stage;
    }

    public boolean isOpen() {
        return open;
    }

    public int getSelectedShieldHits() {
        return selectedShieldHits;
    }

    public void open() {
        open = true;
        window.setVisible(true);
        window.setTouchable(Touchable.enabled);
    }

    public void close() {
        open = false;
        window.setVisible(false);
        window.setTouchable(Touchable.disabled);
        stage.setKeyboardFocus(null);
    }

    public void render(float delta) {
        if (!open) return;
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        window.setPosition(
            MathUtils.clamp(window.getX(), 0f, stage.getViewport().getWorldWidth() - window.getWidth()),
            MathUtils.clamp(window.getY(), 0f, stage.getViewport().getWorldHeight() - window.getHeight())
        );
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }

    private static final class ButtonAction {
        private final String label;
        private final Runnable action;

        private ButtonAction(String label, Runnable action) {
            this.label = label;
            this.action = action;
        }
    }
}
