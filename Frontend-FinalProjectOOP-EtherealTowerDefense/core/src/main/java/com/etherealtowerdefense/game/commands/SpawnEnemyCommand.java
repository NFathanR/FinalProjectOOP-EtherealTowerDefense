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

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies) {
        this(pool, enemies, EnemyFactory.Type.BLAST_CRAWLER, null);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies, Vector2 position) {
        this(pool, enemies, EnemyFactory.Type.BLAST_CRAWLER, position);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies, EnemyFactory.Type type) {
        this(pool, enemies, type, null);
    }

    public SpawnEnemyCommand(EnemyPool pool, List<Enemy> enemies,
                             EnemyFactory.Type type, Vector2 position) {
        this.pool = pool;
        this.enemies = enemies;
        this.type = type;
        this.position = position == null ? null : new Vector2(position);
    }

    @Override
    public void execute() {
        Enemy enemy = pool.obtain(type);
        if (position != null) enemy.getPosition().set(position);
        enemies.add(enemy);
    }
}
