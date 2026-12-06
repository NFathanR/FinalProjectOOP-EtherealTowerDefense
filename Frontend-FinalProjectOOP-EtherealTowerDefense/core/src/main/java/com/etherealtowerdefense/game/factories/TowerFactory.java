package com.etherealtowerdefense.game.factories;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.Map;

import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.pools.ProjectilePool;
import com.etherealtowerdefense.game.effects.SplashIndicatorManager;
import com.etherealtowerdefense.game.strategies.*;
import com.etherealtowerdefense.game.audio.SoundManager;

public class TowerFactory implements Disposable {

    private final ProjectilePool projectiles;
    private final Texture cannon;
    private final Texture cannonball;
    private final Texture cannonRotor;
    private final Texture rotorBullet;
    private final Texture mortar;
    private final Texture mortarRound;
    private final Texture caesarShield;
    private final SplashIndicatorManager splashIndicators;
    private final Map<String, Texture> elementalTextures = new HashMap<>();
    private final SoundManager soundManager; // SFX tower (SEN)

    public TowerFactory(
        ProjectilePool p,
        Texture c,
        Texture cb,
        Texture cr,
        Texture rb,
        Texture m,
        Texture mr,
        Texture cs,
        SplashIndicatorManager splashIndicators,
        SoundManager soundManager
    ) {
        projectiles = p;
        cannon = c;
        cannonball = cb;
        cannonRotor = cr;
        rotorBullet = rb;
        mortar = m;
        mortarRound = mr;
        caesarShield = cs;
        this.splashIndicators = splashIndicators;

        loadElementTextures("cannon");
        loadElementTextures("mortar");
        loadElementTextures("caesarshield");
        loadElementTextures("cannonrotor");
    }

    private void loadElementTextures(String towerFolder) {
        String[] elements = {"fire", "ice", "electric", "ether"};
        for (String element : elements) {
            String key = towerFolder + ":" + element;
            String path = "towers/" + towerFolder + "/" + towerFolder + "_" + element + ".png";
            Texture texture = new Texture(Gdx.files.internal(path));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            elementalTextures.put(key, texture);
        }
    }

    private void attachElementTextures(Tower tower, String towerFolder) {
        String[] elements = {"fire", "ice", "electric", "ether"};
        for (String element : elements) {
            tower.setElementTexture(element, elementalTextures.get(towerFolder + ":" + element));
        }
    }

    @Override
    public void dispose() {
        for (Texture texture : elementalTextures.values()) texture.dispose();
        elementalTextures.clear();
        this.soundManager = soundManager; // Menyimpan referensi SFX
    }

    public Tower createCannon() {
        Tower tower = new Tower(cannon, 250, 325, 90, 200f,
            new CannonStrategy(projectiles, cannonball, soundManager));
        tower.setDisplayInfo("Cannon", "Physical", "Long-range artillery");
        attachElementTextures(tower, "cannon");
        return tower;
    }

    public Tower createCannonRotor() {
        Tower tower = new Tower(cannonRotor, 250, 325, 90, 170f,
            new CannonRotorStrategy(projectiles, rotorBullet, soundManager));
        tower.setDisplayInfo("Cannon Rotor", "Physical", "Double-barrel burst artillery");
        attachElementTextures(tower, "cannonrotor");
        return tower;
    }

    public Tower createCaesarShield() {
        Tower tower = new Tower(caesarShield, 250, 250, 110, 105,
            new CaesarShieldStrategy(splashIndicators, soundManager));
        tower.setDisplayInfo("Caesar Shield", "Physical", "Defensive support");
        attachElementTextures(tower, "caesarshield");
        return tower;
    }

    public Tower createMortar() {
        Tower tower = new Tower(mortar, 250, 300, 90, 330,
            new MortarStrategy(projectiles, mortarRound, soundManager));
        tower.setDisplayInfo("Mortar", "Physical", "Area damage artillery");
        attachElementTextures(tower, "mortar");
        return tower;
    }
}
