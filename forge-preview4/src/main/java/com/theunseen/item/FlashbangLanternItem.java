package com.theunseen.item;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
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
 * Фонарь-Вспышка:
 * - ПКМ запускает ослепляющий конус света (14 блоков, угол ~65°);
 * - Ослепляет и оглушает всех ужасов в конусе на 70 тиков, прерывает рывок Frenzied.
 */
public class FlashbangLanternItem extends Item {

    private static final double CONE_RANGE = 14.0D;
    private static final double MIN_COS_ANGLE = Math.cos(Math.toRadians(34.0D));
    private static final int STUN_TICKS = 70;
    private static final int COOLDOWN_TICKS = 200;

    public FlashbangLanternItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide) {
            return ActionResult.success(stack);
        }
        if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity)) {
            return ActionResult.pass(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return ActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        Vector3d eyePos = sp.getEyePosition(1.0F);
        Vector3d look = sp.getLookAngle();
        if (look.lengthSqr() > 1.0E-6D) {
            look = look.normalize();
        } else {
            look = new Vector3d(0.0D, 0.0D, 1.0D);
        }

        // Яркая вспышка вдоль конуса
        Vector3d flashPos = eyePos.add(look.scale(2.8D));
        sw.sendParticles(ParticleTypes.FLASH, flashPos.x, flashPos.y, flashPos.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
        for (int i = 1; i <= 10; i++) {
            Vector3d beam = eyePos.add(look.scale(i * 1.15D));
            sw.sendParticles(ParticleTypes.END_ROD, beam.x, beam.y, beam.z, 3, 0.35D, 0.35D, 0.35D, 0.02D);
        }
        sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                ModSounds.FLASHBANG_BLAST.get(), SoundCategory.PLAYERS, 2.0F, 1.0F);

        AxisAlignedBB box = sp.getBoundingBox().inflate(CONE_RANGE);
        List<LivingEntity> horrors = sw.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> e.isAlive() && (e instanceof UnseenEntity || e instanceof FrenziedEntity || e instanceof HorrorGodEntity)
        );

        int blindedCount = 0;
        for (LivingEntity target : horrors) {
            Vector3d toTarget = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(eyePos);
            double distSq = toTarget.lengthSqr();
            if (distSq > CONE_RANGE * CONE_RANGE || distSq < 1.0E-6D) {
                continue;
            }
            double dot = toTarget.normalize().dot(look);
            if (dot < MIN_COS_ANGLE) {
                continue;
            }
            target.addEffect(new EffectInstance(Effects.BLINDNESS, STUN_TICKS, 0, false, true));
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, STUN_TICKS, 4, false, true));
            target.addEffect(new EffectInstance(Effects.WEAKNESS, STUN_TICKS, 1, false, true));

            Vector3d push = toTarget.normalize();
            target.setDeltaMovement(push.x * 0.85D, 0.32D, push.z * 0.85D);
            target.hurtMarked = true;

            if (target instanceof FrenziedEntity) {
                ((FrenziedEntity) target).interruptFrenzyRush(STUN_TICKS);
                ((FrenziedEntity) target).triggerRetreat(sp.position(), 55);
            } else if (target instanceof UnseenEntity) {
                ((UnseenEntity) target).applyTeleportLock(STUN_TICKS);
                ((UnseenEntity) target).triggerRetreat(sp.position(), 50);
            }
            blindedCount++;
        }

        if (blindedCount > 0) {
            HorrorEventHandler.grantAdvancement(sp, HorrorEventHandler.ADV_BLIND_THE_STALKER);
        }

        sp.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        if (!sp.isCreative()) {
            stack.hurtAndBreak(1, sp, p -> p.broadcastBreakEvent(hand));
        }
        return ActionResult.consume(stack);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.flashbang_lantern").withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.flashbang_lantern.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
