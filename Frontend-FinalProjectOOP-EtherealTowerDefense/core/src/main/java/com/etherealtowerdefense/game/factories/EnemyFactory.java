package com.etherealtowerdefense.game.factories;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.enemyType.common.Alpeca;
import com.etherealtowerdefense.game.entities.enemyType.common.BlastCrawler;
import com.etherealtowerdefense.game.entities.enemyType.common.Faun;
import com.etherealtowerdefense.game.entities.enemyType.common.Freddle;
import com.etherealtowerdefense.game.entities.enemyType.common.Hoplitai;
import com.etherealtowerdefense.game.entities.enemyType.elite.FreddyFazbear;
import com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu;
import com.etherealtowerdefense.game.audio.SoundManager;

import java.util.List;

public class EnemyFactory {
    public enum Type { BLAST_CRAWLER, ALPECA, FAUN, FREDDLE, HOPLITAI, FREDDY_FAZBEAR, GIRTABLULLU }

    private final Texture blastCrawlerTexture;
    private final Texture alpecaTexture;
    private final Texture faunTexture;
    private final Texture hoplitaiTexture;
    private final Texture freddyTexture;
    private final Texture girtablulluTexture;
    private final List<Vector2> path;
    private final SoundManager soundManager;

    public EnemyFactory(
        Texture blastCrawlerTexture,
        Texture alpecaTexture,
        Texture faunTexture,
        Texture hoplitaiTexture,
        Texture freddyTexture,
        Texture girtablulluTexture,
        List<Vector2> path,
        SoundManager soundManager
    ) {
        this.blastCrawlerTexture = blastCrawlerTexture;
        this.alpecaTexture = alpecaTexture;
        this.faunTexture = faunTexture;
        this.hoplitaiTexture = hoplitaiTexture;
        this.freddyTexture = freddyTexture;
        this.girtablulluTexture = girtablulluTexture;
        this.path = path;
        this.soundManager = soundManager;
    }

    public Enemy create() { return create(Type.BLAST_CRAWLER); }

    public Enemy create(Type type) {
        Enemy enemy;

        switch (type) {
            case ALPECA:
                enemy = new Alpeca(alpecaTexture, path);
                break;

            case FAUN:
                enemy = new Faun(faunTexture, path);
                break;

            case FREDDLE:
                enemy = new Freddle(freddyTexture, path);
                break;

            case HOPLITAI:
                enemy = new Hoplitai(hoplitaiTexture, path);
                break;

            case FREDDY_FAZBEAR:
                enemy = new FreddyFazbear(freddyTexture, path);
                break;

            case GIRTABLULLU:
                enemy = new Girtablullu(girtablulluTexture, path);
                break;

            case BLAST_CRAWLER:
                default:
                enemy = new BlastCrawler(blastCrawlerTexture, path);
                break;
        }
        enemy.setSoundManager(soundManager); // Meneruskan sfx SEN
        return enemy;
    }

    public Enemy createAt(Vector2 position) {
        Enemy enemy = create();
        enemy.getPosition().set(position);
        return enemy;
    }

    public Enemy createAt(Type type, Vector2 position) {
        Enemy enemy = create(type);
        enemy.getPosition().set(position);
        return enemy;
    }
}
