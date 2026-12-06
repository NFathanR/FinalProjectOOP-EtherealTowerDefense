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

    default List<UpgradeStat> getUpgradeStats(String element) {
        return java.util.Collections.emptyList();
    }

    default List<SidebarDetail> getSidebarDetails() {
        return java.util.Collections.emptyList();
    }

    default List<SidebarDetail> getUpgradeDetails(String element) {
        return java.util.Collections.emptyList();
    }

    static SidebarDetail detail(String label, String value) {
        return new SidebarDetail(label, value, value, false, false);
    }

    static SidebarDetail comparison(String label, String currentValue, String upgradedValue) {
        return comparison(label, currentValue, upgradedValue, false);
    }

    static SidebarDetail comparison(String label, String currentValue, String upgradedValue, boolean nerf) {
        return new SidebarDetail(label, currentValue, upgradedValue, true, nerf);
    }

    static String formatTiles(float distance) {
        return String.format(java.util.Locale.US, "%.1f tiles", distance / 40f);
    }

    static void addUpgradeStat(List<UpgradeStat> stats, String name, Float current, Float upgraded, String unit) {
        if (current == null || upgraded == null || Math.abs(current - upgraded) < 0.001f) return;
        stats.add(new UpgradeStat(name, current, upgraded, unit));
    }

    final class UpgradeStat {
        public final String name;
        public final float current;
        public final float upgraded;
        public final String unit;

        private UpgradeStat(String name, float current, float upgraded, String unit) {
            this.name = name;
            this.current = current;
            this.upgraded = upgraded;
            this.unit = unit;
        }
    }

    final class SidebarDetail {
        public final String label;
        public final String currentValue;
        public final String upgradedValue;
        public final boolean comparison;
        public final boolean nerf;

        private SidebarDetail(
            String label,
            String currentValue,
            String upgradedValue,
            boolean comparison,
            boolean nerf
        ) {
            this.label = label;
            this.currentValue = currentValue;
            this.upgradedValue = upgradedValue;
            this.comparison = comparison;
            this.nerf = nerf;
        }
    }

    default boolean usesCustomUpdate() { return false; }

    default void update(Tower tower, List<Enemy> enemies, float delta) { }

    default boolean canTarget(Tower tower, Enemy enemy) { return true; }
    default float getDeadzoneRadius() { return 0f; }
    default void cancelPendingAttacks() { }
}
