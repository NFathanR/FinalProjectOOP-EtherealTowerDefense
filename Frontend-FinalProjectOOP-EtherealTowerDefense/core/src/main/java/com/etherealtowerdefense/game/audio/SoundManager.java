package com.etherealtowerdefense.game.audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;


public class SoundManager {
    //sfx enemy sen
    private final Sound dennyGet;
    private final Sound enemyHitSmall;
    private final Sound enemyHitBoss;

    private final Sound cannonShoot;
    private final Sound cannonHit;

    private final Sound mortarShoot;
    private final Sound mortarHit;

    private final Sound rotorShoot;
    private final Sound rotorHit;

    private final Sound caesarWindup;
    private final Sound caesarAttack;
    private final Sound caesarHit;

    // Pengaturan SFX enemy hit SEN
    private boolean enemyHitEnabled = false;

    public SoundManager() {
        dennyGet = Gdx.audio.newSound(Gdx.files.internal("audio/Enemies/denny_get.mp3"));
        enemyHitSmall = Gdx.audio.newSound(Gdx.files.internal("audio/Enemies/enemy_hit_small.ogg"));
        enemyHitBoss =Gdx.audio.newSound(Gdx.files.internal("audio/Enemies/enemy_hit_boss.ogg"));
        cannonShoot = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/cannon_shoot.ogg"));
        cannonHit = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/cannon_hit.ogg"));
        mortarShoot = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/mortar_shoot.mp3"));
        mortarHit = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/mortar_hit.ogg"));
        rotorShoot = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/rotor_shoot.wav"));
        rotorHit = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/rotor_hit.ogg"));
        caesarWindup = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/caesar_windup.ogg"));
        caesarAttack = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/caesar_attack.ogg"));
        caesarHit = Gdx.audio.newSound(Gdx.files.internal("audio/Towers/caesar_hit.ogg"));

    }

    // SFX dapt duit sne
    public void playDennyGet() {
        dennyGet.play(0.2f);
    }

    // SFX kroco kena attack sem
    public void playEnemyHitSmall() {
        if (enemyHitEnabled) {
            enemyHitSmall.play(0.3f);
        }
    }

    //Sfx bukan kroco kena hit
    public void playEnemyHitBoss() {
        if (enemyHitEnabled) {
            enemyHitBoss.play(0.3f);
        }
    }


    public void playCannonShoot() {
        cannonShoot.play(0.5f);
    }

    public void playCannonHit() {
        cannonHit.play(0.5f);
    }


    public void playMortarShoot() {
        mortarShoot.play(0.3f);
    }

    public void playMortarHit() {
        mortarHit.play(0.8f);
    }


    public void playRotorShoot() {
        rotorShoot.play(0.15f);
    }

    public void playRotorHit() {
        rotorHit.play(0.25f);
    }


    public void playCaesarWindup() {
        caesarWindup.play(0.5f);
    }

    public void playCaesarAttack() {
        caesarAttack.play(0.8f);
    }

    public void playCaesarHit() {
        caesarHit.play(0.25f);
    }

    public void setEnemyHitEnabled(boolean enabled) {
        this.enemyHitEnabled = enabled;
    }

    // Melepaskan seluruh resource SFX (SEN)
    public void dispose() {
        dennyGet.dispose();
        enemyHitSmall.dispose();
        enemyHitBoss.dispose();
        cannonShoot.dispose();
        cannonHit.dispose();
        mortarShoot.dispose();
        mortarHit.dispose();
        rotorShoot.dispose();
        rotorHit.dispose();
        caesarWindup.dispose();
        caesarAttack.dispose();
        caesarHit.dispose();
    }
}
