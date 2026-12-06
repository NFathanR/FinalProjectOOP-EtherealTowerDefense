package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.etherealtowerdefense.game.factories.FontFactory;
import com.etherealtowerdefense.game.network.ApiException;
import com.etherealtowerdefense.game.network.BackendApiClient;
import com.etherealtowerdefense.game.network.SessionManager;

/** Form login / register modal di atas game. */
public class AuthOverlay implements Disposable {

    public enum Mode { LOGIN, REGISTER }

    private static final float W = 1600f;
    private static final float H = 900f;

    private final Stage stage;
    private final Skin skin;
    private final BackendApiClient api;
    private final Label statusLabel;
    private final TextField usernameField;
    private final TextField passwordField;
    private final Label titleLabel;
    private final TextButton submitButton;

    private Mode mode = Mode.LOGIN;
    private Runnable onSuccess;
    private Runnable onCancel;
    private boolean disposed;
    private boolean busy;

    public AuthOverlay(BackendApiClient api) {
        this.api = api;
        stage = new Stage(new FitViewport(W, H));
        skin = buildSkin();

        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Drawable panelBackground = flatDrawable(new Color(0.12f, 0.14f, 0.18f, 0.96f));
        Table panel = new Table();
        panel.setBackground(panelBackground);
        panel.pad(36f);

        titleLabel = new Label("Login", skin, "title");
        usernameField = new TextField("", skin);
        usernameField.setMessageText("Username (3-32)");
        passwordField = new TextField("", skin);
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');
        passwordField.setMessageText("Password");

        statusLabel = new Label("", skin);
        statusLabel.setColor(1f, 0.55f, 0.45f, 1f);
        statusLabel.setWrap(true);

        submitButton = new TextButton("Masuk", skin);
        TextButton cancelButton = new TextButton("Batal", skin);

        submitButton.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                submit();
            }
        });
        cancelButton.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (onCancel != null) onCancel.run();
            }
        });

        panel.add(titleLabel).colspan(2).padBottom(18f).row();
        panel.add(new Label("Username", skin)).left().padRight(12f);
        panel.add(usernameField).width(420f).height(52f).row();
        panel.add(new Label("Password", skin)).left().padRight(12f).padTop(12f);
        panel.add(passwordField).width(420f).height(52f).padTop(12f).row();
        panel.add(statusLabel).colspan(2).width(520f).padTop(16f).row();
        Table buttons = new Table();
        buttons.add(submitButton).width(180f).height(58f).padRight(16f);
        buttons.add(cancelButton).width(180f).height(58f);
        panel.add(buttons).colspan(2).padTop(22f);

        root.add(panel);
        stage.addActor(root);
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        titleLabel.setText(mode == Mode.LOGIN ? "Login" : "Create Account");
        submitButton.setText(mode == Mode.LOGIN ? "Login" : "Create Account");
        setStatus("");
    }

    public void setCallbacks(Runnable onSuccess, Runnable onCancel) {
        this.onSuccess = onSuccess;
        this.onCancel = onCancel;
    }

    public void setStatusMessage(String message) {
        setStatus(message == null ? "" : message);
    }

    public void show() {
        usernameField.setText("");
        passwordField.setText("");
        setStatus("");
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    public Stage getStage() {
        return stage;
    }

    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.ESCAPE && onCancel != null) {
            onCancel.run();
            return true;
        }
        if (keycode == Input.Keys.ENTER) {
            submit();
            return true;
        }
        return false;
    }

    private void submit() {
        if (busy) return;
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            setStatus("Username dan Password is empty.");
            return;
        }
        busy = true;
        setStatus("Connecting to server...");
        submitButton.setDisabled(true);

        if (mode == Mode.REGISTER) {
            api.register(username, password, new BackendApiClient.ResultHandler<>() {
                @Override public void onSuccess(Void value) {
                    busy = false;
                    submitButton.setDisabled(false);
                    setStatus("Account created! Continue login...");
                    setMode(Mode.LOGIN);
                    usernameField.setText(username);
                    passwordField.setText("");
                }

                @Override public void onError(ApiException error) {
                    busy = false;
                    submitButton.setDisabled(false);
                    setStatus(error.getMessage());
                }
            });
        } else {
            api.login(username, password, new BackendApiClient.ResultHandler<>() {
                @Override public void onSuccess(BackendApiClient.LoginResult value) {
                    busy = false;
                    submitButton.setDisabled(false);
                    SessionManager.get().setSession(value.token(), value.username());
                    refreshPersonalScore(() -> {
                        if (onSuccess != null) onSuccess.run();
                    });
                }

                @Override public void onError(ApiException error) {
                    busy = false;
                    submitButton.setDisabled(false);
                    setStatus(error.getMessage());
                }
            });
        }
    }

    private void refreshPersonalScore(Runnable then) {
        String token = SessionManager.get().getToken();
        api.fetchMyScore(token, new BackendApiClient.ResultHandler<>() {
            @Override public void onSuccess(BackendApiClient.ScorePayload value) {
                SessionManager.get().updatePersonalBest(value.bestScore(), value.bestWave(), value.rank());
                if (then != null) then.run();
            }

            @Override public void onError(ApiException error) {
                if (then != null) then.run();
            }
        });
    }

    private void setStatus(String message) {
        statusLabel.setText(message == null ? "" : message);
    }

    private Skin buildSkin() {
        Skin s = new Skin();
        BitmapFont font = FontFactory.get(28);
        BitmapFont titleFont = FontFactory.get(40);
        s.add("default-font", font);
        s.add("title-font", titleFont);
        s.add("default", new TextField.TextFieldStyle(font, Color.WHITE, flatDrawable(Color.WHITE),
            flatDrawable(new Color(0.2f, 0.22f, 0.28f, 1f)), flatDrawable(new Color(0.35f, 0.52f, 0.86f, 1f))));
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        s.add("default", labelStyle);
        s.add("title", new Label.LabelStyle(titleFont, Color.WHITE));
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = flatDrawable(new Color(0.28f, 0.34f, 0.48f, 1f));
        buttonStyle.over = flatDrawable(new Color(0.38f, 0.46f, 0.62f, 1f));
        buttonStyle.down = flatDrawable(new Color(0.18f, 0.22f, 0.32f, 1f));
        s.add("default", buttonStyle);
        return s;
    }

    private static Drawable flatDrawable(Color color) {
        Pixmap pixmap = new Pixmap(8, 8, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(texture);
    }

    @Override public void dispose() {
        if (disposed) return;
        disposed = true;
        stage.dispose();
        skin.dispose();
    }
}
