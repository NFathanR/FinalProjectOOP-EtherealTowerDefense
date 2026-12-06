
package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.strategies.AttackStrategy;

import java.util.ArrayList;
import java.util.List;

public class TowerSidebar extends Table implements Disposable {

    public interface ActionsListener {
        void onMove(Tower tower);
        void onSell(Tower tower);
        void onUpgrade(Tower tower, String element);
        void onPriorityChanged(Tower tower);
        default int getMoveCost(Tower tower) { return 0; }
    }

    private static final String[] ELEMENTS = {
        "fire", "electric", "ice", "ether"
    };

    private static final float SIDEBAR_Y = -180f;
    private static final float BUTTON_BOP_DURATION = 0.16f;
    private static final float BUTTON_COST_FONT_SCALE = 0.8f;
    private static final float BUTTON_COST_GAP = 5f;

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
    private final Label.LabelStyle upgradeValueStyle =
        new Label.LabelStyle(smallFont, new Color(.35f, .9f, .48f, 1f));
    private final Label.LabelStyle upgradeNerfStyle =
        new Label.LabelStyle(smallFont, new Color(1f, .35f, .35f, 1f));

    private final Table stats = new Table();
    private final ScrollPane statsScroll = new ScrollPane(stats);
    private final Table elementRow = new Table();
    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable statBackground;
    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable upgradeStatBackground;
    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable upgradeNerfBackground;

    private final com.badlogic.gdx.scenes.scene2d.utils.Drawable physicalElementDrawable;
    private final Label elementLabel = new Label("Physical", grey);
    private final Label nameLabel = new Label("Tower", white);
    private final Label uniqueLabel = new Label("", grey);
    private final Label priorityLabel = new Label("First", white);
    private final Label moveLabel = new Label("Move", white);
    private final Label sellLabel = new Label("Sell", white);
    private final Label upgradeCost = new Label("-", white);
    private final Label sellValue = new Label("", white);
    private final Label buyCost = new Label("-", white);

    private Image buyDenny;
    private Image sellDenny;
    private final Image towerIcon;
    private final Image elementIcon;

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
        statBackground = makeRounded(new Color(.075f, .075f, .075f, 1f));
        upgradeStatBackground = makeRounded(new Color(.07f, .13f, .09f, 1f));
        upgradeNerfBackground = makeRounded(new Color(.14f, .075f, .075f, 1f));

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

        physicalElementDrawable = new TextureRegionDrawable(
            new com.badlogic.gdx.graphics.g2d.TextureRegion(load("icons/icon_physical.png"))
        );
        elementIcon = new Image(physicalElementDrawable);

        elementIcon.setSize(22, 22);
        elementIcon.setPosition(14, 831);
        elementIcon.setTouchable(Touchable.disabled);
        addActor(elementIcon);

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

        statsScroll.setBounds(12, 365, 296, 205);
        statsScroll.setScrollingDisabled(true, false);
        statsScroll.setFadeScrollBars(false);
        statsScroll.setOverscroll(false, false);
        statsScroll.setScrollbarsVisible(true);
        stats.top().left();
        addActor(statsScroll);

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

        buyCost.setFontScale(BUTTON_COST_FONT_SCALE);
        buyCost.setAlignment(com.badlogic.gdx.utils.Align.center);
        buyCost.setTouchable(Touchable.disabled);
        addActor(buyCost);

        sellDenny = new Image(dennyTexture);
        sellDenny.setSize(18, 18);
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
        return tower.getUpgradeCost(element);
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable getElementDrawable(String element) {
        if ("physical".equals(element)) {
            return physicalElementDrawable;
        }
        for (int i = 0; i < ELEMENTS.length; i++) {
            if (ELEMENTS[i].equals(element)) return elementColor[i];
        }
        return physicalElementDrawable;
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
        selectedElement = selected != null && selected.hasUpgrade()
            ? selected.getUpgradedElement()
            : "fire";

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

        row.setBackground(statBackground);

        Label nameLabel = new Label(name, statStyle);
        Label valueLabel = new Label(value, statStyle);

        fitText(nameLabel, 1.05f);
        fitText(valueLabel, 1.05f);

        row.add(nameLabel)
            .left()
            .expandX()
            .padLeft(12);

        row.add(valueLabel)
            .right()
            .padRight(12);

        stats.add(row)
            .width(296)
            .height(28)
            .padBottom(3)
            .row();
    }

    private void addUpgradeStat(AttackStrategy.UpgradeStat stat) {
        Table row = new Table();

        boolean attackSpeed = "ATK Speed".equals(stat.name);
        boolean isBuff = attackSpeed
            ? stat.upgraded < stat.current
            : stat.upgraded > stat.current;
        row.setBackground(isBuff ? upgradeStatBackground : upgradeNerfBackground);
        Label.LabelStyle changeStyle = isBuff ? upgradeValueStyle : upgradeNerfStyle;

        Label name = new Label(stat.name, statStyle);
        String currentValue = "DMG".equals(stat.name)
            ? damageValue(stat.current)
            : value(stat.current);
        String upgradedValue = "DMG".equals(stat.name)
            ? damageValue(stat.upgraded)
            : value(stat.upgraded);
        Label current = new Label(currentValue + stat.unit, statStyle);
        Label arrow = new Label(">", changeStyle);
        Label upgraded = new Label(upgradedValue + stat.unit, changeStyle);
        fitText(name, 1.05f);
        fitText(current, 1.05f);
        arrow.setFontScale(1.05f);
        fitText(upgraded, 1.05f);

        row.add(name).left().expandX().padLeft(12f);
        row.add(current).right().padRight(8f);
        row.add(arrow).center().padRight(8f);
        row.add(upgraded).right().padRight(12f);
        stats.add(row).width(296f).height(29f).padBottom(3f).row();
    }

    private String damageValue(float damage) {
        return String.valueOf((int) Math.ceil(damage));
    }

    private void addDetail(AttackStrategy.SidebarDetail detail, boolean preview) {
        Table row = new Table();
        boolean nerf = preview && detail.nerf;
        row.setBackground(preview
            ? (nerf ? upgradeNerfBackground : upgradeStatBackground)
            : statBackground);
        Label.LabelStyle valueStyle = nerf ? upgradeNerfStyle : upgradeValueStyle;
        Label label = new Label(detail.label, statStyle);
        fitText(label, 1.05f);
        row.add(label).left().expandX().padLeft(12f);

        if (preview && detail.comparison) {
            Label current = new Label(detail.currentValue, statStyle);
            Label arrow = new Label(">", valueStyle);
            Label upgraded = new Label(detail.upgradedValue, valueStyle);
            fitText(current, 1.05f);
            arrow.setFontScale(1.05f);
            fitText(upgraded, 1.05f);
            row.add(current).right().padRight(8f);
            row.add(arrow).center().padRight(8f);
            row.add(upgraded).right().padRight(12f);
        } else {
            String valueText = preview ? detail.upgradedValue : detail.currentValue;
            Label value = new Label(valueText, preview ? valueStyle : statStyle);
            fitText(value, 1.05f);
            value.setAlignment(com.badlogic.gdx.utils.Align.right);
            row.add(value).right().expandX().fillX().padRight(12f);
        }
        stats.add(row).width(296f).height(28f).padBottom(3f).row();
    }

    private void fitText(Label label, float baseScale) {
        int length = label.getText().length();
        float scale = length > 13 ? 0.78f : length >= 9 ? 0.88f : baseScale;
        label.setFontScale(scale);
    }

    private void updateSellText() {
        sellLabel.setVisible(!confirmingSell);
        sellValue.setVisible(confirmingSell);

        String value = "+" + (tower == null ? 0 : tower.getSellRefund());
        sellValue.setText(value);

        sellDenny.setVisible(confirmingSell);
        if (confirmingSell) {
            GlyphLayout valueLayout = new GlyphLayout(font, value);
            float scale = BUTTON_COST_FONT_SCALE;
            float valueWidth = valueLayout.width * scale;
            float maxValueWidth = 82f;
            if (valueWidth > maxValueWidth) {
                scale *= maxValueWidth / valueWidth;
                valueWidth = maxValueWidth;
            }
            float groupWidth = 18f + BUTTON_COST_GAP + valueWidth;
            float groupX = 188f + (123f - groupWidth) / 2f;
            sellDenny.setPosition(groupX, 36f);
            sellValue.setFontScale(scale);
            sellValue.setBounds(groupX + 18f + BUTTON_COST_GAP, 20f, valueWidth, 50f);
        } else {
            sellValue.setFontScale(BUTTON_COST_FONT_SCALE);
        }
    }

    private void updateMoveButtonLayout() {
        int moveCost = tower == null || upgradeMode ? 0 : listener == null ? 0 : listener.getMoveCost(tower);
        boolean showCost = upgradeMode || moveCost > 0;
        buyDenny.setVisible(showCost);
        buyCost.setVisible(showCost);

        if (showCost) {
            String costText = String.valueOf(upgradeMode ? getElementCost(selectedElement) : moveCost);
            buyCost.setText(costText);
            buyCost.setFontScale(BUTTON_COST_FONT_SCALE);
            GlyphLayout costLayout = new GlyphLayout(font, costText);
            float costWidth = costLayout.width * BUTTON_COST_FONT_SCALE;
            float groupWidth = 18f + BUTTON_COST_GAP + costWidth;
            float groupX = 13f + 184f - 20f - groupWidth;
            buyDenny.setSize(18f, 18f);
            buyDenny.setPosition(groupX, 36f);
            buyCost.setBounds(groupX + 18f + BUTTON_COST_GAP, 20f, costWidth, 50f);
            moveLabel.setBounds(13f, 20f, groupX - 18f, 50f);
        } else {
            moveLabel.setBounds(8f, 20f, 184f, 50f);
        }
    }

    private void refresh() {
        if (tower == null) return;

        String displayElement = upgradeMode ? selectedElement : tower.getUpgradedElement();
        nameLabel.setText(tower.getDisplayName());
        elementLabel.setText(upgradeMode
            ? tower.getElementName(displayElement)
            : tower.getElementName());
        elementIcon.setDrawable(getElementDrawable(displayElement));

        uniqueLabel.setText(
            "Lifetime Damage: "
                + Math.round(tower.getLifetimeDamage())
        );

        towerIcon.setDrawable(
            new TextureRegionDrawable(
                new com.badlogic.gdx.graphics.g2d.TextureRegion(
                    tower.getTextureForElement(displayElement)
                )
            )
        );

        elementIcon.setVisible(true);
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

        int selectedCost = getElementCost(selectedElement);
        upgradeCost.setText(String.valueOf(selectedCost));

        stats.clearChildren();

        if (upgradeMode) {
            for (AttackStrategy.UpgradeStat stat : tower.getUpgradeStats(selectedElement)) {
                addUpgradeStat(stat);
            }
            for (AttackStrategy.SidebarDetail detail : tower.getUpgradeDetails(selectedElement)) {
                addDetail(detail, true);
            }
            statsScroll.setY(315f);
        } else {
            for (Tower.StatLine line : tower.getSidebarStats()) {
                String statValue = line.value == null ? "-" : line.value.get();
                addStat(line.label, statValue);
            }
            for (AttackStrategy.SidebarDetail detail : tower.getSidebarDetails()) {
                addDetail(detail, false);
            }
            statsScroll.setY(365f);
        }

        stats.setWidth(296f);
        stats.pack();
        statsScroll.layout();
        statsScroll.setScrollY(0f);
        stats.top().left();

        if (upgradeMode) {
            elementRow.toFront();
        }

        updateSellText();
        updateMoveButtonLayout();
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        if (tower != null) {
            uniqueLabel.setText(
                "Lifetime Damage: "
                    + Math.round(tower.getLifetimeDamage())
            );
            updateMoveButtonLayout();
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
