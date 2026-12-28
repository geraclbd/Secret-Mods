package com.theunseen.horror;

import com.theunseen.init.ModEntities;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.monster.MonsterEntity;

/**
 * Throttled one-time AvoidEntityGoal added to animals and villagers via HorrorPanicMixin
 * so farms do not run getEntitiesOfClass on every tick.
 */
public final class HorrorAvoidGoal extends AvoidEntityGoal<MonsterEntity> {

    private int scanCooldown;

    public HorrorAvoidGoal(CreatureEntity mob, float maxDist, double walkSpeed, double sprintSpeed) {
        super(
                mob,
                MonsterEntity.class,
                maxDist,
                walkSpeed,
                sprintSpeed,
                entity -> entity != null && entity.isAlive()
                        && ModEntities.HORRORS_TAG.contains(entity.getType())
        );
        this.scanCooldown = mob.getRandom().nextInt(10);
    }

    @Override
    public boolean canUse() {
        if (this.pathNav == null || this.mob.getNavigation() == null) {
            return false;
        }
        if (this.scanCooldown > 0) {
            this.scanCooldown--;
            return false;
        }
        this.scanCooldown = 10;
        return super.canUse();
    }
}
