package com.etherealtowerdefense.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

/** Dynamic tower purchase cards displayed in the bottom-bar card slit. */
public class TowerCardUI extends Actor implements Disposable {
    public interface Listener {
        void onTowerCardSelected(String towerId);
    }

    private static final float CARD_WIDTH = 128f;
    private static final float CARD_HEIGHT = 180f;
    private static final float CARD_BOTTOM = 22f;
    private static final float CARD_GAP = 17f;
    private static final float SLIT_X = 201f;
    private static final float SLIT_Y = 12f;
    private static final float SLIT_WIDTH = 1038f;
    private static final float SLIT_HEIGHT = 45f;
    private static final float SELECTED_RAISE = 30f;
    private static final float FADE_SPEED = 6f;

    private static final class Card {
        final String id;
        final int cost;
        final Texture towerTexture;
        float raise;
        float insufficientAlpha;

        Card(String id, int cost, Texture towerTexture) {
            this.id = id;
            this.cost = cost;
            this.towerTexture = towerTexture;
        }
    }

    private final List<Card> cards = new ArrayList<>();
    private final List<Texture> textures = new ArrayList<>();
    private final Texture baseTexture;
    private final Texture selectedTexture;
    private final Texture insufficientTexture;
    private final Texture slitTexture;
    private final BitmapFont costFont;
    private final Listener listener;

    private String selectedId;
    private int dennyAmount;

    public TowerCardUI(List<GameHUD.TowerOption> options, Listener listener,
                       float worldMinY, float worldWidth, float worldHeight) {
        this.listener = listener;

        baseTexture = load("ui/cards/card_base.png");
        selectedTexture = load("ui/cards/card_base_select.png");
        insufficientTexture = load("ui/cards/card_base_insufficient.png");
        slitTexture = load("ui/gameplay/bottom_bar_card_slit.png");
        costFont = FontFactory.create(17f);

        for (GameHUD.TowerOption option : options) {
            cards.add(new Card(option.id, option.cost, load(towerTexturePath(option.id))));
        }

        setBounds(0f, worldMinY, worldWidth, worldHeight);
        setTouchable(Touchable.enabled);

        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y,
                                     int pointer, int button) {
                if (button != 0) return false;

                int index = cardAt(x, y);
                if (index < 0) return false;

                Card card = cards.get(index);

                // Insufficient funds: flash red, but do not select the card.
                if (dennyAmount < card.cost) {
                    flashInsufficient(card.id);
                    return true;
                }

                String next = card.id.equals(selectedId) ? null : card.id;
                selectedId = next;

                if (TowerCardUI.this.listener != null) {
                    TowerCardUI.this.listener.onTowerCardSelected(next);
                }

                return true;
            }
        });
    }

    private String towerTexturePath(String id) {
        switch (id) {
            case "CANNON": return "towers/cannon/cannon.png";
            case "MORTAR": return "towers/mortar/mortar.png";
            case "CAESAR_SHIELD": return "towers/caesarshield/caesarshield.png";
            case "CANNON_ROTOR": return "towers/cannonrotor/cannonrotor.png";
            default: throw new IllegalArgumentException("Unknown tower card: " + id);
        }
    }

    private Texture load(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        return texture;
    }

    private float cardX(int index) {
        float totalWidth = cards.size() * CARD_WIDTH
            + Math.max(0, cards.size() - 1) * CARD_GAP;
        float startX = (1600f - totalWidth) / 2f;
        return startX - 80f + index * (CARD_WIDTH + CARD_GAP);
    }

    private int cardAt(float x, float y) {
        for (int i = 0; i < cards.size(); i++) {
            float left = cardX(i);
            float bottom = CARD_BOTTOM;
            float raised = cards.get(i).raise;
            if (x >= left && x <= left + CARD_WIDTH
                && y >= bottom + raised && y <= bottom + raised + CARD_HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    public void setSelectedTower(String id) {
        selectedId = id;
    }

    public void setDennyAmount(int amount) {
        dennyAmount = Math.max(0, amount);
    }

    /** Triggers the insufficient-state fade for a card without changing selection. */
    public void flashInsufficient(String id) {
        for (Card card : cards) {
            if (card.id.equals(id)) {
                card.insufficientAlpha = 1f;
                break;
            }
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        for (Card card : cards) {
            float targetRaise = card.id.equals(selectedId)
                ? SELECTED_RAISE : 0f;

            card.raise += (targetRaise - card.raise)
                * Math.min(1f, delta * 15f);

            // Briefly show the insufficient-funds texture, then fade it away.
            card.insufficientAlpha = Math.max(
                0f, card.insufficientAlpha - delta * FADE_SPEED
            );
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float originY = getY();

        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            float x = getX() + cardX(i);
            float y = originY + CARD_BOTTOM + card.raise;

            batch.setColor(Color.WHITE);
            batch.draw(baseTexture, x, y, CARD_WIDTH, CARD_HEIGHT);

            if (card.id.equals(selectedId)) {
                batch.draw(selectedTexture, x, y, CARD_WIDTH, CARD_HEIGHT);
            }

            if (card.insufficientAlpha > 0.005f) {
                batch.setColor(1f, 1f, 1f, card.insufficientAlpha * parentAlpha);
                batch.draw(insufficientTexture, x, y, CARD_WIDTH, CARD_HEIGHT);
                batch.setColor(Color.WHITE);
            }

            float towerSize = 91f;
            batch.draw(card.towerTexture,
                x + (CARD_WIDTH - towerSize) / 2f,
                y + 43f,
                towerSize, towerSize);

            drawCost(batch, card, x, y, parentAlpha);
        }

        // The slit lip is deliberately drawn last so the cards appear tucked into it.
        batch.setColor(Color.WHITE);
        batch.draw(slitTexture, getX() + SLIT_X, originY + SLIT_Y,
            SLIT_WIDTH, SLIT_HEIGHT);
        batch.setColor(Color.WHITE);
    }

    private void drawCost(Batch batch, Card card, float x, float y, float parentAlpha) {
        String value = String.valueOf(Math.max(0, card.cost));
        int digits = Math.max(5, value.length());
        String padded = value;
        while (padded.length() < digits) padded = "0" + padded;

        float scale = Math.min(1f, 5f / digits);
        costFont.getData().setScale(scale);

        GlyphLayout layout = new GlyphLayout();
        layout.setText(costFont, padded);

        float textX = x + 42f;
        float baseline = y + CARD_HEIGHT - 17f;
        int leadingZeros = digits - value.length();
        String grey = padded.substring(0, leadingZeros);
        String whiteDigits = padded.substring(leadingZeros);

        costFont.setColor(Color.GRAY);
        costFont.draw(batch, grey, textX, baseline);

        GlyphLayout greyLayout = new GlyphLayout();
        greyLayout.setText(costFont, grey);

        costFont.setColor(Color.WHITE);
        costFont.draw(batch, whiteDigits, textX + greyLayout.width, baseline);

        costFont.setColor(Color.WHITE);
        costFont.getData().setScale(1f);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        for (Texture texture : textures) texture.dispose();
        costFont.dispose();
    }

    @Override
    public Actor hit(float x, float y, boolean touchable) {
        if (touchable && getTouchable() != Touchable.enabled) {
            return null;
        }

        return cardAt(x, y) >= 0 ? this : null;
    }
}
