package com.etherealtowerdefense.game.commands;

import com.etherealtowerdefense.game.entities.Tower;
import com.etherealtowerdefense.game.factories.TowerFactory;

public class BuyTowerCommand implements GameCommand {

    public enum Kind {
        CANNON,
        CANNON_ROTOR,
        MORTAR,
        CAESAR_SHIELD
    }

    // Tower prices in hotbar order: Cannon, Mortar, Caesar Shield, Cannon Rotor.
    public static int getCost(Kind kind) {
        switch (kind) {
            case CANNON: return 300;
            case MORTAR: return 700;
            case CAESAR_SHIELD: return 1000;
            case CANNON_ROTOR: return 750;
            default: throw new IllegalArgumentException("Unknown tower kind: " + kind);
        }
    }

    private final Kind kind;
    private final TowerFactory factory;
    private final java.util.function.Consumer<Tower> result;

    public BuyTowerCommand(
        Kind k,
        TowerFactory f,
        java.util.function.Consumer<Tower> r
    ) {
        kind = k;
        factory = f;
        result = r;
    }

    @Override
    public void execute() {
        Tower tower;
        switch (kind) {
            case CANNON:
                tower = factory.createCannon();
                break;
            case CANNON_ROTOR:
                tower = factory.createCannonRotor();
                break;
            case MORTAR:
                tower = factory.createMortar();
                break;
            case CAESAR_SHIELD:
                tower = factory.createCaesarShield();
                break;
            default:
                throw new IllegalStateException("Unknown tower kind: " + kind);
        }
        tower.setPurchaseCost(getCost(kind));
        result.accept(tower);
    }
}
