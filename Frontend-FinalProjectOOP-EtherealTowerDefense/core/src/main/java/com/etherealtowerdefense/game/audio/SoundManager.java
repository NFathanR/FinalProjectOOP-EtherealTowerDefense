package com.etherealtowerdefense.game.audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Map;

public class SoundManager {
    private static final int MAX_INSTANCES_PER_SOUND = 7;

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
    private final Map<Sound, Deque<Long>> soundInstances = new IdentityHashMap<>();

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
        playLimited(dennyGet, 0.2f);
    }

    // SFX kroco kena attack sem
    public void playEnemyHitSmall() {
        if (enemyHitEnabled) {
            playLimited(enemyHitSmall, 0.3f);
        }
    }

    //Sfx bukan kroco kena hit
    public void playEnemyHitBoss() {
        if (enemyHitEnabled) {
            playLimited(enemyHitBoss, 0.3f);
        }
    }


    public void playCannonShoot() {
        playLimited(cannonShoot, 0.5f);
    }

    public void playCannonHit() {
        playLimited(cannonHit, 0.8f);
    }


    public void playMortarShoot() {
        playLimited(mortarShoot, 0.3f);
    }

    public void playMortarHit() {
        playLimited(mortarHit, 0.8f);
    }


    public void playRotorShoot() {
        playLimited(rotorShoot, 0.15f);
    }

    public void playRotorHit() {
        playLimited(rotorHit, 0.25f);
    }


    public void playCaesarWindup() {
        playLimited(caesarWindup, 0.5f);
    }

    public void playCaesarAttack() {
        playLimited(caesarAttack, 0.8f);
    }

    public void playCaesarHit() {
        playLimited(caesarHit, 0.25f);
    }

    private void playLimited(Sound sound, float volume) {
        Deque<Long> instances = soundInstances.computeIfAbsent(sound, ignored -> new ArrayDeque<>());
        if (instances.size() >= MAX_INSTANCES_PER_SOUND) {
            sound.stop(instances.removeFirst());
        }

        long instanceId = sound.play(volume);
        if (instanceId >= 0L) instances.addLast(instanceId);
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
        soundInstances.clear();
    }
}
