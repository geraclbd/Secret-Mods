package com.theunseen.item;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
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
 * Коса Безумия:
 * - Широкий круговой удар в радиусе 3.8 блока по ближайшим ужасам;
 * - Прерывает рывок безумца (FrenziedEntity.interruptFrenzyRush).
 */
public class FrenziedScytheItem extends SwordItem {

    private static final double SWEEP_RADIUS = 3.8D;
    private static final int STUN_TICKS = 60;

    private static final IItemTier SCYTHE_TIER = new IItemTier() {
        @Override
        public int getUses() {
            return 1450;
        }

        @Override
        public float getSpeed() {
            return 7.5F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 3.5F;
        }

        @Override
        public int getLevel() {
            return 3;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.FRENZIED_CLAW.get());
        }
    };

    public FrenziedScytheItem(Properties properties) {
        super(SCYTHE_TIER, 3, -2.65F, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (target == null || attacker == null || !(target.level instanceof ServerWorld)) {
            return result;
        }
        ServerWorld sw = (ServerWorld) target.level;

        if (target instanceof FrenziedEntity) {
            ((FrenziedEntity) target).interruptFrenzyRush(STUN_TICKS);
        }

        AxisAlignedBB sweepBox = target.getBoundingBox().inflate(SWEEP_RADIUS, 1.5D, SWEEP_RADIUS);
        List<LivingEntity> nearby = sw.getEntitiesOfClass(
                LivingEntity.class,
                sweepBox,
                e -> e.isAlive() && e != target && e != attacker
                        && (e instanceof FrenziedEntity || e instanceof UnseenEntity || e instanceof HorrorGodEntity)
        );
        DamageSource src = (attacker instanceof PlayerEntity)
                ? DamageSource.playerAttack((PlayerEntity) attacker)
                : DamageSource.mobAttack(attacker);

        for (LivingEntity extra : nearby) {
            extra.hurt(src, 4.5F);
            Vector3d away = new Vector3d(extra.getX() - attacker.getX(), 0.0D, extra.getZ() - attacker.getZ());
            double lenSq = away.lengthSqr();
            if (lenSq > 1.0E-6D) {
                double inv = 1.0D / Math.sqrt(lenSq);
                extra.setDeltaMovement(away.x * inv * 0.72D, 0.30D, away.z * inv * 0.72D);
                extra.hurtMarked = true;
            }
            if (extra instanceof FrenziedEntity) {
                ((FrenziedEntity) extra).interruptFrenzyRush(STUN_TICKS);
            }
        }
        sw.sendParticles(
                ModParticles.SHADOW_SMOKE.get(),
                target.getX(), target.getY() + 1.0D, target.getZ(),
                10, 0.85D, 0.25D, 0.85D, 0.05D
        );
        return result;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.frenzied_scythe").withStyle(TextFormatting.RED));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.frenzied_scythe.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
