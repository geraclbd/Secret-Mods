package com.theunseen.entity.ai;

/**
 * Shared 10-state finite-state machine for all Advanced Entity Expansion creatures.
 */
public enum HorrorAIState {
    DORMANT(0),
    OBSERVING(1),
    INVESTIGATING(2),
    STALKING(3),
    HIDING(4),
    AMBUSHING(5),
    HUNTING(6),
    ATTACKING(7),
    RETREATING(8),
    RECOVERING(9);

    public final int id;

    HorrorAIState(int id) {
        this.id = id;
    }

    public static HorrorAIState fromId(int id) {
        HorrorAIState[] vals = values();
        if (id < 0 || id >= vals.length) {
            return DORMANT;
        }
        return vals[id];
    }
}
