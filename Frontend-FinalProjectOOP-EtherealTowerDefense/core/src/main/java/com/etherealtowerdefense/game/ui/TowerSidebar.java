
package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.etherealtowerdefense.game.entities.Tower;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class TowerSidebar extends Table implements Disposable {

    public interface ActionsListener {
        void onMove(Tower tower);
        void onSell(Tower tower);
        void onUpgrade(Tower tower, String element);
        void onPriorityChanged(Tower tower);
    }

    private static final String[] ELEMENTS = {
        "fire", "electric", "ice", "ether"
    };

    private static final float SIDEBAR_Y = -180f;
    private static final float BUTTON_BOP_DURATION = 0.16f;

    private final List<Texture> textures = new ArrayList<>();

    private final BitmapFont font = FontFactory.create(22f);
    private final BitmapFont smallFont = FontFactory.create(15f);

    private final Label.LabelStyle white =
        new Label.LabelStyle(font, Color.WHITE);

    private final Label.LabelStyle grey =
        new Label.LabelStyle(
            smallFont,
            new Color(.62f, .62f, .62f, 1f)
        );

    private final Label.LabelStyle statStyle =
        new Label.LabelStyle(
            smallFont,
            new Color(.68f, .68f, .68f, 1f)
        );

    private final Table stats = new Table();
    private final Table elementRow = new Table();

    private final Label elementLabel = new Label("Physical", grey);
    private final Label nameLabel = new Label("Tower", white);
    private final Label uniqueLabel = new Label("", grey);
    private final Label priorityLabel = new Label("First", white);
    private final Label moveLabel = new Label("Move", white);
    private final Label sellLabel = new Label("Sell", white);
    private final Label upgradeCost = new Label("-", white);
    private final Label sellValue = new Label("", white);
    private final Label buyCost = new Label("-", grey);

    private Image buyDenny;
    private Image sellDenny;
    private final Image towerIcon;

    private final ImageButton upgradeButton;
    private final ImageButton leftPriority;
    private final ImageButton rightPriority;
    private final ImageButton moveButton;
    private final ImageButton sellButton;
    private final ImageButton[] elementButtons = new ImageButton[4];
    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable[] elementGrey = new com.badlogic.gdx.scenes.scene2d.utils.Drawable[4];
    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable[] elementColor =
        new com.badlogic.gdx.scenes.scene2d.utils.Drawable[4];

    private final ActionsListener listener;

    private Tower tower;
    private Texture dennyTexture;

    private boolean upgradeMode;
    private boolean confirmingSell;
    private boolean open;

    private String selectedElement = "fire";

    private Image priorityBg;

    public TowerSidebar(ActionsListener listener) {
        this.listener = listener;

        setTransform(false);

        Texture background = load("ui/sidebar/towersidebar.png");

        Image bg = new Image(background);
        addActor(bg);

        bg.setTouchable(Touchable.enabled);
        bg.setBounds(0, 0, 320, 900);

        bg.addListener(new com.badlogic.gdx.scenes.scene2d.InputListener() {
            @Override
            public boolean touchDown(
                InputEvent event,
                float x,
                float y,
                int pointer,
                int button
            ) {
                return true;
            }
        });

        towerIcon = new Image();
        towerIcon.setScaling(com.badlogic.gdx.utils.Scaling.fit);
        addActor(towerIcon);
        towerIcon.setTouchable(Touchable.disabled);
        towerIcon.setBounds(196, 690, 108, 145);

        elementLabel.setFontScale(.95f);

        nameLabel.setWrap(true);
        nameLabel.setAlignment(com.badlogic.gdx.utils.Align.topLeft);
        nameLabel.setBounds(14, 750, 176, 82);
        nameLabel.setFontScale(1.45f);

        uniqueLabel.setFontScale(.82f);

        addActor(elementLabel);
        elementLabel.setTouchable(Touchable.disabled);
        elementLabel.setPosition(40, 832);

        addActor(nameLabel);
        nameLabel.setTouchable(Touchable.disabled);
        nameLabel.setBounds(14, 744, 176, 70);
        nameLabel.setWrap(true);
        nameLabel.setAlignment(com.badlogic.gdx.utils.Align.topLeft);

        addActor(uniqueLabel);
        uniqueLabel.setTouchable(Touchable.disabled);
        uniqueLabel.setPosition(14, 690);

        Image physical = new Image(
            new TextureRegionDrawable(
                new com.badlogic.gdx.graphics.g2d.TextureRegion(
                    load("icons/icon_physical.png")
                )
            )
        );

        physical.setSize(22, 22);
        physical.setPosition(14, 831);
        physical.setTouchable(Touchable.disabled);
        addActor(physical);

        elementLabel.setPosition(42, 832);

        Image upgradeBase = new Image(
            load("ui/sidebar/towersidebar_upgrade.png")
        );

        upgradeBase.setBounds(8, 578, 304, 49);
        upgradeBase.setTouchable(Touchable.disabled);
        addActor(upgradeBase);

        upgradeButton = imageButton(
            "ui/sidebar/towersidebar_upgrade_button.png",
            "ui/sidebar/towersidebar_upgrade_button_click.png"
        );

        upgradeButton.setBounds(238, 578, 76, 49);
        addActor(upgradeButton);

        upgradeButton.addListener(click(upgradeButton, this::toggleUpgrade));

        addActor(elementRow);
        elementRow.setBounds(18, 530, 284, 36);
        elementRow.setTouchable(Touchable.childrenOnly);

        for (int i = 0; i < ELEMENTS.length; i++) {
            final String element = ELEMENTS[i];

            ImageButton button = imageButton(
                "icons/icon_" + element + ".png",
                "icons/icon_" + element + ".png"
            );

            elementButtons[i] = button;
            elementColor[i] = button.getStyle().imageUp;          // keep the original full-color drawable
            elementGrey[i]  = grayscaleDrawable("icons/icon_" + element + ".png");

            elementRow.add(button)
                .size(36, 36)
                .padRight(26);

            button.addListener(click(button, () -> selectElement(element)));
        }

        stats.setBounds(12, 365, 296, 205);
        stats.top().left();
        addActor(stats);

        priorityBg = new Image(
            makeSolid(new Color(.075f, .075f, .075f, 1f))
        );

        priorityBg.setBounds(38, 108, 224, 45);
        priorityBg.setTouchable(Touchable.disabled);
        addActor(priorityBg);

        leftPriority = imageButton(
            "ui/sidebar/towersidebar_style_button.png",
            "ui/sidebar/towersidebar_style_button_click.png"
        );

        rightPriority = imageButton(
            "ui/sidebar/towersidebar_style_button.png",
            "ui/sidebar/towersidebar_style_button_click.png"
        );

        leftPriority.setBounds(2, 96, 80, 70);
        rightPriority.setBounds(238, 96, 80, 70);

        leftPriority.setTransform(true);
        leftPriority.setOrigin(com.badlogic.gdx.utils.Align.center);
        leftPriority.setRotation(180f);

        addActor(leftPriority);
        addActor(rightPriority);

        leftPriority.addListener(click(leftPriority, () -> cyclePriority(-1)));
        rightPriority.addListener(click(rightPriority, () -> cyclePriority(1)));

        priorityLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        priorityLabel.setFontScale(1.05f);
        priorityLabel.setBounds(68, 108, 180, 50);
        priorityLabel.setTouchable(Touchable.disabled);

        addActor(priorityLabel);

        moveButton = imageButton(
            "ui/sidebar/towersidebar_move_button.png",
            "ui/sidebar/towersidebar_move_button_click.png"
        );

        sellButton = imageButton(
            "ui/sidebar/towersidebar_sell_button.png",
            "ui/sidebar/towersidebar_sell_button_click.png"
        );

        moveButton.setBounds(13, 20, 184, 50);
        sellButton.setBounds(188, 20, 123, 50);

        addActor(moveButton);
        addActor(sellButton);

        moveButton.addListener(click(moveButton, this::handleMoveButton));
        sellButton.addListener(click(sellButton, this::handleSell));

        addActor(moveLabel);
        moveLabel.setTouchable(Touchable.disabled);
        moveLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        moveLabel.setBounds(8, 20, 184, 50);

        addActor(sellLabel);
        sellLabel.setTouchable(Touchable.disabled);
        sellLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        sellLabel.setBounds(198, 20, 114, 50);

        addActor(sellValue);
        sellValue.setTouchable(Touchable.disabled);
        sellValue.setAlignment(com.badlogic.gdx.utils.Align.center);
        sellValue.setBounds(198, 20, 114, 50);

        dennyTexture = load("icons/icon_denny.png");

        buyDenny = new Image(dennyTexture);
        buyDenny.setSize(18, 18);
        buyDenny.setPosition(151, 36);
        buyDenny.setTouchable(Touchable.disabled);
        addActor(buyDenny);

        buyCost.setFontScale(.8f);
        buyCost.setPosition(171, 34);
        buyCost.setTouchable(Touchable.disabled);
        addActor(buyCost);

        sellDenny = new Image(dennyTexture);
        sellDenny.setSize(18, 18);
        sellDenny.setPosition(282, 36);
        sellDenny.setTouchable(Touchable.disabled);
        addActor(sellDenny);

        setSize(320, 900);
        setPosition(1600, SIDEBAR_Y);
        setVisible(false);
        setTouchable(Touchable.childrenOnly);

        refresh();
    }

    private Texture load(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        textures.add(texture);
        return texture;
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable grayscaleDrawable(String path) {
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(Gdx.files.internal(path));
        for (int y = 0; y < pixmap.getHeight(); y++) {
            for (int x = 0; x < pixmap.getWidth(); x++) {
                int pixel = pixmap.getPixel(x, y);
                int a = pixel & 0xff;
                int r = (pixel >>> 24) & 0xff;
                int g = (pixel >>> 16) & 0xff;
                int b = (pixel >>> 8) & 0xff;
                int grey = (int)(r * .299f + g * .587f + b * .114f);
                pixmap.drawPixel(x, y, (grey << 24) | (grey << 16) | (grey << 8) | a);
            }
        }
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        textures.add(texture);
        return new TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(texture));
    }

    private int getElementCost(String element) {
        String name = tower.getDisplayName();
        if ("Cannon".equals(name)) return "fire".equals(element) ? 500 : "ether".equals(element) ? 400 : 300;
        if ("Mortar".equals(name)) return "fire".equals(element) ? 700 : "ether".equals(element) ? 900 : 500;
        if ("Cannon Rotor".equals(name) && "ether".equals(element)) return 1000;
        return 500;
    }

    private String effectDescription(String element) {
        String type = tower.getDisplayName();
        if ("fire".equals(element)) {
            if ("Caesar Shield".equals(type)) return "Burn 3s";
            if ("Mortar".equals(type)) return "Fire field 7s";
            if ("Cannon".equals(type)) return "+15 DMG / Burn 7s";
            return "Burn 7s";
        }
        if ("ice".equals(element)) {
            if ("Caesar Shield".equals(type)) return "Slow 3s";
            if ("Mortar".equals(type)) return "Ice field 7s";
            return "Slow 7s";
        }
        if ("electric".equals(element)) {
            if ("Cannon".equals(tower.getDisplayName())) return "ATK Speed 0.5s";
            if ("Mortar".equals(tower.getDisplayName())) return "3 shots / -50% DMG";
            if ("Caesar Shield".equals(type)) return "3 hits / -50% DMG";
            return "Burst delay 0.18s";
        }
        if ("ether".equals(element)) {
            if ("Cannon".equals(tower.getDisplayName())) return "Splash";
            if ("Mortar".equals(tower.getDisplayName())) return "Stun 3s";
            if ("Caesar Shield".equals(tower.getDisplayName())) return "Stun 3s / 3rd swing";
            return "Stun 0.3s";
        }
        return "";
    }

    private ImageButton imageButton(String up, String down) {
        ImageButton.ImageButtonStyle style =
            new ImageButton.ImageButtonStyle();

        style.imageUp = new TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(load(up))
        );

        style.imageDown = new TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(load(down))
        );

        style.imageChecked = style.imageUp;
        style.imageOver = style.imageUp;

        return new ImageButton(style);
    }

    /**
     * Mouse and keyboard both call the same action. Mouse feedback is handled
     * by ImageButton's native imageDown state; keyboard feedback uses a
     * separate overlay so a held mouse button cannot suppress the flash.
     */
    private ClickListener click(ImageButton button, Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                activateButton(button, action, false);
            }
        };
    }


    private void activateButton(
        ImageButton button,
        Runnable action,
        boolean keyboard
    ) {
        if (button == null || action == null) return;

        if (keyboard) {
            ImageButton.ImageButtonStyle style = button.getStyle();

            com.badlogic.gdx.scenes.scene2d.utils.Drawable originalUp =
                style.imageUp;

            style.imageUp = style.imageDown;

            button.addAction(Actions.sequence(
                Actions.delay(BUTTON_BOP_DURATION),
                Actions.run(() -> style.imageUp = originalUp)
            ));
        }

        action.run();
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable makeSolid(Color color) {
        com.badlogic.gdx.graphics.Pixmap pixmap =
            new com.badlogic.gdx.graphics.Pixmap(
                1,
                1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888
            );

        pixmap.setColor(color);
        pixmap.fill();

        Texture texture = new Texture(pixmap);
        pixmap.dispose();

        textures.add(texture);

        return new TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(texture)
        );
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable makeRounded(Color color) {
        int width = 296;
        int height = 31;
        int radius = 11;

        com.badlogic.gdx.graphics.Pixmap pixmap =
            new com.badlogic.gdx.graphics.Pixmap(
                width,
                height,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888
            );

        pixmap.setBlending(
            com.badlogic.gdx.graphics.Pixmap.Blending.None
        );

        pixmap.setColor(color);

        pixmap.fillRectangle(radius, 0, width - 2 * radius, height);
        pixmap.fillRectangle(0, radius, width, height - 2 * radius);

        pixmap.fillCircle(radius, radius, radius);
        pixmap.fillCircle(width - radius - 1, radius, radius);
        pixmap.fillCircle(radius, height - radius - 1, radius);
        pixmap.fillCircle(
            width - radius - 1,
            height - radius - 1,
            radius
        );

        Texture texture = new Texture(pixmap);

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();
        textures.add(texture);

        return new TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(texture)
        );
    }

    public void show(Tower selected) {
        clearActions();

        tower = selected;
        confirmingSell = false;
        upgradeMode = false;
        selectedElement = "fire";

        setVisible(true);
        open = true;

        setTouchable(Touchable.childrenOnly);

        addAction(
            Actions.moveTo(
                1280,
                SIDEBAR_Y,
                .16f,
                com.badlogic.gdx.math.Interpolation.pow2Out
            )
        );

        refresh();
    }

    public void hide() {
        clearActions();

        tower = null;
        open = false;

        setTouchable(Touchable.disabled);

        addAction(
            Actions.sequence(
                Actions.moveTo(
                    1600,
                    SIDEBAR_Y,
                    .16f,
                    com.badlogic.gdx.math.Interpolation.pow2In
                ),
                Actions.visible(false)
            )
        );
    }

    private void toggleUpgrade() {
        if (tower == null || tower.hasUpgrade()) return;

        upgradeMode = !upgradeMode;
        refresh();
    }

    private void selectElement(String element) {
        if (tower == null || !upgradeMode) return;

        selectedElement = element;
        refresh();
    }

    private void cyclePriority(int direction) {
        if (tower == null) return;

        tower.cycleTargetPriority(direction);

        priorityLabel.setText(
            title(tower.getTargetPriority().name())
        );

        if (listener != null) {
            listener.onPriorityChanged(tower);
        }
    }

    private void handleMoveButton() {
        if (tower == null || listener == null) return;

        if (upgradeMode) {
            listener.onUpgrade(tower, selectedElement);
        } else {
            listener.onMove(tower);
        }
    }

    private void handleSell() {
        if (tower == null) return;

        if (!confirmingSell) {
            confirmingSell = true;
            updateSellText();
        } else if (listener != null) {
            listener.onSell(tower);
        }
    }

    public boolean handleKeyboardShortcut(int keycode) {
        if (tower == null || !open || !isVisible()) {
            return false;
        }

        switch (keycode) {
            case Input.Keys.A:
                if (upgradeMode) return false;
                activateButton(leftPriority, () -> cyclePriority(-1), true);
                return true;

            case Input.Keys.D:
                if (upgradeMode) return false;
                activateButton(rightPriority, () -> cyclePriority(1), true);
                return true;

            case Input.Keys.W:
                activateButton(moveButton, this::handleMoveButton, true);
                return true;

            case Input.Keys.S:
                activateButton(sellButton, this::handleSell, true);
                return true;

            case Input.Keys.Q:
                activateButton(upgradeButton, this::toggleUpgrade, true);
                return true;

            default:
                return false;
        }
    }

    private String title(String text) {
        return text.substring(0, 1)
            + text.substring(1).toLowerCase();
    }

    private String value(Float value) {
        return value == null
            ? "-"
            : (
            Math.abs(value - Math.round(value)) < .001f
                ? String.valueOf(Math.round(value))
                : String.format(
                java.util.Locale.US,
                "%.1f",
                value
            )
        );
    }

    private void addStat(String name, String value) {
        Table row = new Table();

        row.setBackground(
            makeRounded(new Color(.075f, .075f, .075f, 1f))
        );

        Label nameLabel = new Label(name, statStyle);
        Label valueLabel = new Label(value, statStyle);

        nameLabel.setFontScale(1.05f);
        valueLabel.setFontScale(1.05f);

        row.add(nameLabel)
            .left()
            .expandX()
            .padLeft(12);

        row.add(valueLabel)
            .right()
            .padRight(12);

        stats.add(row)
            .width(296)
            .height(31)
            .padBottom(5)
            .row();
    }

    private void updateSellText() {
        sellLabel.setVisible(!confirmingSell);
        sellValue.setVisible(confirmingSell);

        sellValue.setText("+" + (tower == null ? 0 : tower.getSellRefund()));

        sellDenny.setVisible(confirmingSell);
    }

    private void refresh() {
        if (tower == null) return;

        nameLabel.setText(tower.getDisplayName());
        elementLabel.setText(tower.getElementName());

        uniqueLabel.setText(
            "Lifetime Damage: "
                + Math.round(tower.getLifetimeDamage())
        );

        towerIcon.setDrawable(
            new TextureRegionDrawable(
                new com.badlogic.gdx.graphics.g2d.TextureRegion(
                    tower.getTexture()
                )
            )
        );

        elementLabel.setVisible(true);
        nameLabel.setVisible(true);
        uniqueLabel.setVisible(true);
        towerIcon.setVisible(true);

        elementRow.setVisible(upgradeMode);

        for (int i = 0; i < ELEMENTS.length; i++) {
            boolean selected = ELEMENTS[i].equals(selectedElement);

            com.badlogic.gdx.scenes.scene2d.utils.Drawable drawable =
                selected ? elementColor[i] : elementGrey[i];

            ImageButton.ImageButtonStyle style = elementButtons[i].getStyle();
            style.imageUp      = drawable;
            style.imageDown    = drawable;
            style.imageOver    = drawable;
            style.imageChecked = drawable;

            elementButtons[i].setColor(Color.WHITE);
        }

        priorityLabel.setText(
            title(tower.getTargetPriority().name())
        );

        leftPriority.setVisible(!upgradeMode);
        rightPriority.setVisible(!upgradeMode);
        priorityLabel.setVisible(!upgradeMode);
        priorityBg.setVisible(!upgradeMode);

        moveLabel.setText(upgradeMode ? "Buy" : "Move");
        moveLabel.setVisible(true);

        buyDenny.setVisible(upgradeMode);
        buyCost.setVisible(upgradeMode);

        int selectedCost = getElementCost(selectedElement);
        buyCost.setText(String.valueOf(selectedCost));
        upgradeCost.setText(String.valueOf(selectedCost));

        stats.clearChildren();

        if (upgradeMode) {
            float damage = tower.getAttackDamage() == null ? 0f : tower.getAttackDamage();
            float interval = tower.getAttackSpeed() == null ? 0f : tower.getAttackSpeed();
            float dps = tower.getDps() == null ? 0f : tower.getDps();
            float nextDamage = damage;
            float nextInterval = interval;
            float nextDps = dps;
            String type = tower.getDisplayName();
            if ("Cannon".equals(type)) {
                if ("fire".equals(selectedElement)) nextDamage += 15f;
                if ("electric".equals(selectedElement)) nextInterval = .5f;
                nextDps = nextDamage / nextInterval;
            } else if ("Mortar".equals(type)) {
                if ("electric".equals(selectedElement)) { nextDamage *= .5f; nextDps = nextDamage * 3f / nextInterval; }
                if ("ether".equals(selectedElement)) { nextInterval += 1f; nextDps = nextDamage / nextInterval; }
            } else if ("Cannon Rotor".equals(type)) {
                if ("electric".equals(selectedElement)) { nextDamage *= .2f; nextInterval = .18f; nextDps = nextDamage / nextInterval; }
            } else if ("Caesar Shield".equals(type)) {
                if ("electric".equals(selectedElement)) { nextDamage *= .5f; nextDps = nextDamage * 3f / Math.max(1.8f, interval); }
            }
            addStat("DMG", value(damage) + " > " + value(nextDamage));
            addStat("DPS", value(dps) + " > " + value(nextDps));
            addStat("ATK Speed", value(interval) + "s > " + value(nextInterval) + "s");
            addStat("Range", value(tower.getRange()));
            addStat("Effect", effectDescription(selectedElement));
            stats.setY(315f);
        } else {
            for (Tower.StatLine line : tower.getSidebarStats()) {
                String statValue = line.value == null ? "-" : line.value.get();
                addStat(line.label, statValue);
            }
            if (tower.hasUpgrade()) {
                String effect = effectDescription(tower.getUpgradedElement());
                if ("Caesar Shield".equals(tower.getDisplayName()) && "ether".equals(tower.getUpgradedElement()))
                    effect = "Stun 3s (every 3rd swing)";
                if ("Cannon Rotor".equals(tower.getDisplayName()) && "ether".equals(tower.getUpgradedElement()))
                    effect = "Stun 0.3s";
                addStat("Effect", effect);
            }
            stats.setY(365f);
        }

        stats.top().left();

        if (upgradeMode) {
            elementRow.toFront();
        }

        updateSellText();
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        if (tower != null) {
            uniqueLabel.setText(
                "Lifetime Damage: "
                    + Math.round(tower.getLifetimeDamage())
            );
        }
    }

    @Override
    public void dispose() {
        for (Texture texture : textures) {
            texture.dispose();
        }

        font.dispose();
        smallFont.dispose();
    }
}
