package com.etherealtowerdefense.game.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class MusicManager {
    private final Music mainMenuMusic;
    private final Music intermissionMusic;
    private final Music wave1Music;
    private final Music wave2Music;
    private final Music wave3Music;
    private final Music wave4Music;
    private Music currentWaveMusic;
    private final Music houndMusic;
    private final Music girtablulluMusic;
    private final Music lateIntermissionMusic;

    private static final float MUSIC_VOLUME = 0.5f;
    private static final float FADE_DURATION = 1f;
    private static final float GAME_OVER_VOLUME = 0.15f;
    private static final float DUCK_FADE_DURATION = 0.65f;

    private Music fadingOutMusic;
    private Music fadingInMusic;
    private float fadeTimer;
    private Music activeMusic;
    private float fadeStartVolume;

    private boolean gameOverDucked;
    private float duckMultiplier = 1f;
    private float duckTarget = 1f;

    public MusicManager() {
        mainMenuMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Prophecy (Instrumental).mp3"));
        intermissionMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Time To Play.mp3"));
        wave1Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/19%.mp3"));
        wave2Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/39%.mp3"));
        wave3Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/79%.mp3"));
        wave4Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/99%.mp3"));
        houndMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Hound Ulidim.mp3"));
        girtablulluMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Girtablullu.mp3"));
        lateIntermissionMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/混沌ζ.mp3"));
    }

    private void setMusicVolume(Music music, float baseVolume) {
        if (music != null) music.setVolume(Math.max(0f, Math.min(1f, baseVolume * duckMultiplier)));
    }

    public void setGameOverDucked(boolean ducked) {
        gameOverDucked = ducked;
        duckTarget = ducked ? GAME_OVER_VOLUME / MUSIC_VOLUME : 1f;
    }

    public void playMainMenuMusic() {
        resetAllMusic();

        activeMusic = mainMenuMusic;
        mainMenuMusic.setLooping(true);
        setMusicVolume(mainMenuMusic, 0.7f);
        mainMenuMusic.play();
    }

    private void resetAllMusic() {
        Music[] allMusic = {
            mainMenuMusic,
            intermissionMusic,
            wave1Music,
            wave2Music,
            wave3Music,
            wave4Music,
            houndMusic,
            girtablulluMusic,
            lateIntermissionMusic
        };

        for (Music music : allMusic) {
            music.stop();
            music.setPosition(0f);
        }

        currentWaveMusic = null;
        activeMusic = null;
        fadingOutMusic = null;
        fadingInMusic = null;
        fadeTimer = 0f;
        fadeStartVolume = 0f;

        gameOverDucked = false;
        duckMultiplier = 1f;
        duckTarget = 1f;
    }

    public void playIntermissionMusic(int wave) {
        Music selectedMusic;
        if (wave >= 40) {
            intermissionMusic.pause();
            selectedMusic = lateIntermissionMusic;
        } else {
            lateIntermissionMusic.pause();
            selectedMusic = intermissionMusic;
        }
        selectedMusic.setLooping(true);
        setMusicVolume(selectedMusic, MUSIC_VOLUME);
        selectedMusic.play();
        activeMusic = selectedMusic;
    }

    private Music getWaveMusic(int wave) {
        if (isGirtablulluWave(wave)) return girtablulluMusic;
        if (wave <= 10) return wave1Music;
        if (wave <= 20) return wave2Music;
        if (wave <= 30) return wave3Music;
        if (wave < 40) return wave4Music;
        return houndMusic;
    }

    private boolean isGirtablulluWave(int wave) {
        return wave >= 40 && (wave - 40) % 10 == 0;
    }

    public void playWaveMusic(int wave) {
        currentWaveMusic = getWaveMusic(wave);
        if (isGirtablulluWave(wave)) {
            restartGirtablulluTheme();
        } else {
            transitionMusic(currentWaveMusic);
        }
    }

    private void restartGirtablulluTheme() {
        Music from = activeMusic;
        if (from == girtablulluMusic) {
            girtablulluMusic.stop();
            girtablulluMusic.setPosition(0f);
            girtablulluMusic.setLooping(true);
            setMusicVolume(girtablulluMusic, 0f);
            girtablulluMusic.play();
            activeMusic = girtablulluMusic;
            fadingOutMusic = null;
            fadingInMusic = girtablulluMusic;
            fadeTimer = 0f;
            fadeStartVolume = 0f;
        } else {
            transitionMusic(girtablulluMusic);
        }
    }

    public void endWaveMusic(int wave) {
        Music to = wave >= 40 ? lateIntermissionMusic : intermissionMusic;
        transitionMusic(to);
    }

    public void stopMainMenuMusic() {
        mainMenuMusic.stop();
        activeMusic = null;
    }

    private void transitionMusic(Music to) {
        Music from = activeMusic;
        if (from == to) {
            fadingOutMusic = null;
            fadingInMusic = null;
            fadeTimer = 0f;
            if (activeMusic != null) setMusicVolume(activeMusic, MUSIC_VOLUME);
            return;
        }

        fadingOutMusic = from;
        fadingInMusic = to;
        fadeStartVolume = from != null ? from.getVolume() / Math.max(duckMultiplier, 0.0001f) : 0f;
        fadeTimer = 0f;
    }

    public void update(float delta) {
        float duckStep = Math.min(1f, delta / DUCK_FADE_DURATION);
        if (duckMultiplier < duckTarget) duckMultiplier = Math.min(duckTarget, duckMultiplier + duckStep);
        else if (duckMultiplier > duckTarget) duckMultiplier = Math.max(duckTarget, duckMultiplier - duckStep);

        if (fadingOutMusic != null) {
            fadeTimer += delta;
            float progress = Math.min(fadeTimer / FADE_DURATION, 1f);
            setMusicVolume(fadingOutMusic, fadeStartVolume * (1f - progress));
            if (progress >= 1f) {
                fadingOutMusic.pause();
                activeMusic = null;
                fadingOutMusic = null;
                fadeTimer = 0f;
            }
        } else if (fadingInMusic != null) {
            if (fadeTimer == 0f) {
                fadingInMusic.setLooping(true);
                setMusicVolume(fadingInMusic, 0f);
                fadingInMusic.play();
                activeMusic = fadingInMusic;
            }
            fadeTimer += delta;
            float progress = Math.min(fadeTimer / FADE_DURATION, 1f);
            setMusicVolume(fadingInMusic, MUSIC_VOLUME * progress);
            if (progress >= 1f) {
                fadingInMusic = null;
                fadeTimer = 0f;
            }
        }

        if (activeMusic != null && fadingInMusic == null && fadingOutMusic == null) {
            setMusicVolume(activeMusic, MUSIC_VOLUME);
        }
    }

    public void dispose() {
        mainMenuMusic.dispose();
        intermissionMusic.dispose();
        lateIntermissionMusic.dispose();
        wave1Music.dispose();
        wave2Music.dispose();
        wave3Music.dispose();
        wave4Music.dispose();
        houndMusic.dispose();
        girtablulluMusic.dispose();
    }
}
