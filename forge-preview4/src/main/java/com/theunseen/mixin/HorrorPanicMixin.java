package com.theunseen.mixin;

import com.theunseen.horror.HorrorAvoidGoal;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class HorrorPanicMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void theunseen$registerHorrorAvoidGoal(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        if (self.level == null || self.level.isClientSide) {
            return;
        }
        boolean isAnimal = self instanceof AnimalEntity;
        boolean isVillager = self instanceof AbstractVillagerEntity;
        if (!isAnimal && !isVillager) {
            return;
        }
        if (!(self instanceof CreatureEntity) || self.goalSelector == null || self.getNavigation() == null) {
            return;
        }
        double walkSpeed = isVillager ? 0.85D : 1.35D;
        double sprintSpeed = isVillager ? 1.05D : 1.65D;
        self.goalSelector.addGoal(
                1,
                new HorrorAvoidGoal((CreatureEntity) self, 14.0F, walkSpeed, sprintSpeed)
        );
    }
}
