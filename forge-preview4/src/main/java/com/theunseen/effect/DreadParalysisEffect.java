package com.theunseen.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;

public class DreadParalysisEffect extends Effect {

    private static final String SLOW_UUID = "8d4b7c21-3f9a-4e82-9a12-71c5b3f80419";

    public DreadParalysisEffect() {
        super(EffectType.HARMFUL, 0x3A0610);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                SLOW_UUID,
                -0.22D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity != null && entity.isSprinting()) {
            entity.setSprinting(false);
        }
    }
}
