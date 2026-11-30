package com.etherealtowerdefense.game.audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class MusicManager {
    private final Music mainMenuMusic;
    private final Music intermissionMusic;
    private final Music wave1Music; //lagu wave 1-10 SNE
    private final Music wave2Music;
    private final Music wave3Music;
    private final Music wave4Music;
    private Music currentWaveMusic; //menyimpan musik wave yang sedang digunakan SEN
    private final Music houndMusic;
    private final Music girtablulluMusic;
    private final Music lateIntermissionMusic; //intermission stlh wave 40
    private static final float MUSIC_VOLUME = 0.5f; //konfig, volume, dan durasi fade sen
    private static final float FADE_DURATION = 1f;
    private Music fadingOutMusic; //save music utk pross transisis SEN
    private Music fadingInMusic;
    private float fadeTimer = 0f;  //save waktu berlangsungnya fade
    private Music activeMusic; //save musci yg lagi jalan
    private float fadeStartVolume; //save volume awal sblm fade out

    //intinya tempat ngeload music dari file yes SEN
    public MusicManager() {
        //yaa namanya music menu utama di load SEN
        mainMenuMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/60%的遐想.mp3"));
        intermissionMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Time To Play.mp3"));
        wave1Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/19%.mp3"));
        wave2Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/39%.mp3"));
        wave3Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/79%.mp3"));
        wave4Music = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/99%.mp3"));
        houndMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Hound Ulidim.mp3"));
        girtablulluMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/Girtablullu.mp3"));
        lateIntermissionMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/Music/混沌ζ.mp3"));
    }

    //main musik main menu nyaa ya oke yes SEN
    public void playMainMenuMusic() {
        activeMusic = mainMenuMusic;
        mainMenuMusic.setLooping(true);
        mainMenuMusic.setVolume(MUSIC_VOLUME);
        mainMenuMusic.play();
    }

    //baca nama methodnya woy SEN
    public void playIntermissionMusic(int wave) {
        Music selectedMusic; //pilih music inter SEN

        if (wave >= 40) {
            intermissionMusic.pause();
            selectedMusic = lateIntermissionMusic;
        } else {
            lateIntermissionMusic.pause();
            selectedMusic = intermissionMusic;
        }

        selectedMusic.setLooping(true);
        selectedMusic.setVolume(MUSIC_VOLUME);
        selectedMusic.play();
        activeMusic = selectedMusic;
    }

    //yah nentuin lagu berdaraskan wavenya SEN
    private Music getWaveMusic(int wave) {

        //music prioritas bos, jalan pas wave diatas dan 40 dan setiap kelipatan 10 wave ya 50, 60 dst SEN
        if (wave >= 40 && (wave - 40) % 10 == 0) {
            return girtablulluMusic;
        }

        if (wave <= 10) {
            return wave1Music;
        } else if (wave <= 20) {
            return wave2Music;
        } else if (wave <= 30) {
            return wave3Music;
        } else if (wave < 40) {
            return wave4Music;
        } else {
            return houndMusic;
        }
    }


    //baca method nya woy SEN
    public void playWaveMusic(int wave) {
        currentWaveMusic = getWaveMusic(wave); //nentuin musik wave nya SEN
        transitionMusic(currentWaveMusic); //mulai transisi musik SEN

    }

    //masuk ke intermission setelah wave selesai SEN
    public void endWaveMusic(int wave) {

        Music to;
        if (wave >= 40) {
            to = lateIntermissionMusic;
        } else {
            to = intermissionMusic;
        }

        transitionMusic(to);
    }

    // setop musik main menu (SEN)
    public void stopMainMenuMusic() {
        mainMenuMusic.stop();
        activeMusic = null;
    }

    private void transitionMusic(Music to) {
        Music from = activeMusic;

        if (from == to) { //supaya gak transisi ke lagu yg sama SEN
            fadingOutMusic = null;
            fadingInMusic = null;
            fadeTimer = 0f;

            if (activeMusic != null) {
                activeMusic.setVolume(MUSIC_VOLUME);
            }
            return;
        }

        //nentuin music yg kena fade (out yg saat ini, In next music)
        fadingOutMusic = from;
        fadingInMusic = to;

        if (from != null) {
            fadeStartVolume = from.getVolume();
        } else {
            fadeStartVolume = 0f;
        }
        fadeTimer = 0f; //set waktu transisi lagi
    }

    public void update(float delta) {
        if (fadingOutMusic != null) {
            fadeTimer += delta;
            float progress = Math.min(fadeTimer / FADE_DURATION, 1f); //ngitung  progress secra berkala sampai fadetimer = 1f
            fadingOutMusic.setVolume(fadeStartVolume * (1f - progress)); // turunin volumne

            if (progress >= 1f) { //intinya cek fadeout (1 detik)
                fadingOutMusic.pause(); //fadeout dipause supaya lagu gak ngulang dari awal
                activeMusic = null; //NO MUSIC -Abuelita
                fadingOutMusic = null; //nandain fade out kelar
                fadeTimer = 0f; //ya reset timer
            }

        } else if (fadingInMusic != null) {//start musci dari volume 0
            if (fadeTimer == 0f) {
                fadingInMusic.setLooping(true);
                fadingInMusic.setVolume(0f);
                fadingInMusic.play();
                activeMusic = fadingInMusic; //yah update musik active saat ini
            }

            fadeTimer += delta;
            float progress = Math.min(fadeTimer / FADE_DURATION, 1f);
            fadingInMusic.setVolume(MUSIC_VOLUME * progress);

            if (progress >= 1f) {
                fadingInMusic = null;
                fadeTimer = 0f;
            }
        }
    }

    // melepaskan seluruh resource musik ketika game ditutup SEN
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
