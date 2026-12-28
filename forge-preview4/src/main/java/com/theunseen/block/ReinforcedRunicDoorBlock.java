package com.theunseen.block;

import net.minecraft.block.DoorBlock;

/**
 * Укреплённая руническая дверь:
 * - 5x прочность и взрывоустойчивость;
 * - Полный иммунитет к ночному газлайтингу (WorldParanoiaDirector), CabinSiegeSequence и выбиванию монстрами.
 */
public class ReinforcedRunicDoorBlock extends DoorBlock {

    public ReinforcedRunicDoorBlock(Properties properties) {
        super(properties);
    }
}
