package com.theunseen.nightfall.armor;

import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.NothingEntity;
import com.theunseen.init.ModEffects;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Full-set tactical armor bonuses (MK-I Mobility, MK-II Heavy Assault, MK-III Anti-Paranormal, MK-IV Exoskeleton).
 */
public final class NightfallArmorTickHandler {

    private NightfallArmorTickHandler() {
    }

    public static int getFullSetTier(ServerPlayerEntity player) {
        int tier = -1;
        for (EquipmentSlotType slot : new EquipmentSlotType[]{
                EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET}) {
            ItemStack s = player.getItemBySlot(slot);
            if (s.isEmpty() || !(s.getItem() instanceof NightfallArmorItem)) {
                return 0;
            }
            int t = ((NightfallArmorItem) s.getItem()).tier;
            if (tier == -1) {
                tier = t;
            } else if (tier != t) {
                return 0;
            }
        }
        return Math.max(0, tier);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity p = (ServerPlayerEntity) event.player;
        if (p.tickCount % 20 != 0) {
            return;
        }
        int fullTier = getFullSetTier(p);
        if (fullTier == 1) {
            p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 45, 0, false, false));
        } else if (fullTier == 2) {
            p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 45, 0, false, false));
            p.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 45, 0, false, false));
        } else if (fullTier == 3) {
            p.removeEffect(ModEffects.DREAD_PARALYSIS.get());
            p.removeEffect(Effects.BLINDNESS);
            p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 45, 0, false, false));
        } else if (fullTier == 4) {
            ItemStack chest = p.getItemBySlot(EquipmentSlotType.CHEST);
            int energy = chest.getOrCreateTag().getInt("ExoEnergy");
            if (energy < 1000) {
                energy = Math.min(1000, energy + 12);
                chest.getOrCreateTag().putInt("ExoEnergy", energy);
            }
            if (energy >= 20) {
                p.addEffect(new EffectInstance(Effects.JUMP, 45, 0, false, false));
                p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 45, 1, false, false));
                p.removeEffect(ModEffects.DREAD_PARALYSIS.get());
            }
        }
    }

    @SubscribeEvent
    public static void onFall(net.minecraftforge.event.entity.living.LivingFallEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) event.getEntityLiving();
        if (getFullSetTier(p) == 4 && p.getItemBySlot(EquipmentSlotType.CHEST)
                .getOrCreateTag().getInt("ExoEnergy") >= 20) event.setDistance(0.0F);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity p = (ServerPlayerEntity) event.getEntityLiving();
        if (getFullSetTier(p) == 4 && (event.getSource().getEntity() instanceof HorrorGodEntity
                || event.getSource().getEntity() instanceof NothingEntity)) {
            ItemStack chest = p.getItemBySlot(EquipmentSlotType.CHEST);
            int energy = chest.getOrCreateTag().getInt("ExoEnergy");
            if (energy >= 35) {
                chest.getOrCreateTag().putInt("ExoEnergy", energy - 35);
                event.setAmount(event.getAmount() * 0.65F);
            }
        }
    }
}
