package com.etherealtowerdefense.game.strategies;

import com.etherealtowerdefense.game.entities.Enemy;
import com.etherealtowerdefense.game.entities.Tower;
import java.util.List;

public interface AttackStrategy {
    void fire(Tower tower, Enemy target);
    float getFireInterval();
    default void upgrade(String element) { }

    default Float getDamage() { return null; }
    default Float getDps() {
        Float damage = getDamage();
        return damage == null || getFireInterval() <= 0f ? null : damage / getFireInterval();
    }

    default boolean usesCustomUpdate() { return false; }

    default void update(Tower tower, List<Enemy> enemies, float delta) { }

    default boolean canTarget(Tower tower, Enemy enemy) { return true; }
    default float getDeadzoneRadius() { return 0f; }
}
