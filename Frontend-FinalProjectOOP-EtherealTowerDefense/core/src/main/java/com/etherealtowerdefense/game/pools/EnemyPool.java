package com.etherealtowerdefense.game.pools;

import com.badlogic.gdx.utils.Pool;
import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.enemyType.common.Alpeca;
import com.etherealtowerdefense.game.entities.enemyType.common.BlastCrawler;
import com.etherealtowerdefense.game.entities.enemyType.common.Faun;
import com.etherealtowerdefense.game.entities.enemyType.common.Freddle;
import com.etherealtowerdefense.game.entities.enemyType.common.Hoplitai;
import com.etherealtowerdefense.game.entities.enemyType.elite.FreddyFazbear;
import com.etherealtowerdefense.game.entities.enemyType.elite.Girtablullu;
import com.etherealtowerdefense.game.factories.EnemyFactory;
import java.util.EnumMap;
import java.util.Map;

public class EnemyPool {
    private final Map<EnemyFactory.Type, Pool<Enemy>> pools = new EnumMap<>(EnemyFactory.Type.class);

    public EnemyPool(EnemyFactory factory) {
        for (EnemyFactory.Type type : EnemyFactory.Type.values()) {
            pools.put(type, new Pool<Enemy>(8, 128) {
                @Override protected Enemy newObject() { return factory.create(type); }
                @Override protected void reset(Enemy enemy) { enemy.deactivate(); }
            });
        }
    }

    public Enemy obtain(EnemyFactory.Type type) {
        Enemy enemy = pools.get(type).obtain();
        enemy.resetForReuse();
        return enemy;
    }

    public void free(Enemy enemy) {
        if (enemy == null) return;
        enemy.deactivate();
        pools.get(typeOf(enemy)).free(enemy);
    }

    private EnemyFactory.Type typeOf(Enemy enemy) {
        if (enemy instanceof Alpeca) return EnemyFactory.Type.ALPECA;
        if (enemy instanceof Faun) return EnemyFactory.Type.FAUN;
        if (enemy instanceof Freddle) return EnemyFactory.Type.FREDDLE;
        if (enemy instanceof Hoplitai) return EnemyFactory.Type.HOPLITAI;
        if (enemy instanceof FreddyFazbear) return EnemyFactory.Type.FREDDY_FAZBEAR;
        if (enemy instanceof Girtablullu) return EnemyFactory.Type.GIRTABLULLU;
        if (enemy instanceof BlastCrawler) return EnemyFactory.Type.BLAST_CRAWLER;
        throw new IllegalArgumentException("Unknown enemy type: " + enemy.getClass().getName());
    }
}
