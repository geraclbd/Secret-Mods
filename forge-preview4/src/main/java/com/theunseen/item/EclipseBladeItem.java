package com.theunseen.item;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Клинок Затмения:
 * - +60% бонусного урона сущностям ужаса в темноте (свет <= 8);
 * - Блокирует телепортацию и исчезновение UnseenEntity на 4 секунды (80 тиков).
 */
public class EclipseBladeItem extends SwordItem {

    private static final int TELEPORT_LOCK_TICKS = 80;

    private static final IItemTier ECLIPSE_TIER = new IItemTier() {
        @Override
        public int getUses() {
            return 1850;
        }

        @Override
        public float getSpeed() {
            return 8.5F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 4.0F;
        }

        @Override
        public int getLevel() {
            return 4;
        }

        @Override
        public int getEnchantmentValue() {
            return 18;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.SHADOW_REMNANT.get());
        }
    };

    public EclipseBladeItem(Properties properties) {
        super(ECLIPSE_TIER, 3, -2.2F, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (target == null || attacker == null || target.level == null || target.level.isClientSide) {
            return result;
        }
        boolean isHorror = target instanceof UnseenEntity
                || target instanceof FrenziedEntity
                || target instanceof HorrorGodEntity;
        if (!isHorror) {
            return result;
        }

        if (target instanceof UnseenEntity) {
            ((UnseenEntity) target).applyTeleportLock(TELEPORT_LOCK_TICKS);
        }

        if (target.level instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld) target.level;
            int light = sw.getMaxLocalRawBrightness(target.blockPosition());
            if (light <= 8) {
                float bonusDamage = Math.max(4.5F, (this.getDamage() + 1.0F) * 0.60F);
                target.hurt(DamageSource.MAGIC, bonusDamage);
                sw.sendParticles(
                        ModParticles.BLOOD_MIST.get(),
                        target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                        12, 0.35D, 0.45D, 0.35D, 0.04D
                );
                sw.playSound(
                        null, target.getX(), target.getY(), target.getZ(),
                        ModSounds.UNSEEN_HURT.get(), SoundCategory.PLAYERS, 0.9F, 1.35F
                );
            }
        }
        return result;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eclipse_blade").withStyle(TextFormatting.DARK_PURPLE));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eclipse_blade.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
