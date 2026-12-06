package com.etherealtowerdefense.game.commands;

import com.badlogic.gdx.math.Vector2;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.factories.EnemyFactory;
import com.etherealtowerdefense.game.pools.EnemyPool;
import java.util.List;

public class SpawnEnemyCommand implements GameCommand {
    private final EnemyPool pool;
    private final List<Enemy> enemies;
    private final Vector2 position;
    private final EnemyFactory.Type type;
    private final int shieldHits;

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies) {
        this(pool, enemies, EnemyFactory.Type.BLAST_CRAWLER, null, 0);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies, Vector2 position) {
        this(pool, enemies, EnemyFactory.Type.BLAST_CRAWLER, position, 0);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies, EnemyFactory.Type type) {
        this(pool, enemies, type, null, 0);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies, EnemyFactory.Type type, int shieldHits) {
        this(pool, enemies, type, null, shieldHits);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies,
                             EnemyFactory.Type type, Vector2 position) {
        this(pool, enemies, type, position, 0);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies,
                             EnemyFactory.Type type, Vector2 position, int shieldHits) {
        this.pool = pool;
        this.enemies = enemies;
        this.type = type;
        this.position = position == null ? null : new Vector2(position);
        this.shieldHits = Math.max(0, shieldHits);
    }

    @Override
    public void execute() {
        Enemy enemy = pool.obtain(type);
        if (position != null) enemy.getPosition().set(position);
        enemy.setShieldHits(shieldHits);
        enemies.add(enemy);
    }
}
