package com.theunseen.item;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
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
import net.minecraft.util.Util;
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

public class EyeOfHorrorGodItem extends Item {

    private static final int ACTIVE_COOLDOWN_TICKS = 20 * 30; // 30 секунд
    private static final double PASSIVE_GLOW_RADIUS = 24.0D;
    private static final double SHOCKWAVE_RADIUS = 10.0D;

    public EyeOfHorrorGodItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, World level, Entity entity, int itemSlot, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof ServerPlayerEntity)) {
            return;
        }
        if (entity.tickCount % 15 != 0) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        ServerWorld serverWorld = player.getLevel();

        // Пассивно подсвечивает враждебных мобов в темноте в радиусе 24 блоков
        List<LivingEntity> hostiles = serverWorld.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(PASSIVE_GLOW_RADIUS),
                mob -> mob.isAlive() && (mob instanceof IMob)
                        && mob.distanceToSqr(player) <= PASSIVE_GLOW_RADIUS * PASSIVE_GLOW_RADIUS
        );

        for (LivingEntity hostile : hostiles) {
            boolean inDarkness = serverWorld.getMaxLocalRawBrightness(hostile.blockPosition()) < 8
                    || serverWorld.isNight();
            if (inDarkness) {
                hostile.addEffect(new EffectInstance(Effects.GLOWING, 35, 0, true, false));
            }
        }
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(this)) {
            return ActionResult.fail(stack);
        }
        if (level.isClientSide) {
            return ActionResult.sidedSuccess(stack, true);
        }
        if (!(player instanceof ServerPlayerEntity)) {
            return ActionResult.pass(stack);
        }

        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        ServerWorld serverWorld = serverPlayer.getLevel();

        // Shift + ПКМ: повторно пробуждает 20-дневное проклятие
        if (player.isShiftKeyDown()) {
            HorrorWorldData data = HorrorWorldData.get(serverWorld);
            if (data.isCurseCleared() && !data.isParkourActive()) {
                data.setCurseCleared(false);
                data.setDay15Announced(false);
                data.setPendingNightmare(false);
                serverPlayer.sendMessage(
                        new TranslationTextComponent("message.theunseen.curse_reawakened")
                                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                        Util.NIL_UUID
                );
                serverWorld.playSound(
                        null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                        ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 1.8F, 0.55F
                );
                HorrorEventHandler.syncAllPlayers(serverWorld.getServer());
                player.getCooldowns().addCooldown(this, 60);
                if (!serverPlayer.isCreative()) {
                    stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
                }
                return ActionResult.sidedSuccess(stack, false);
            } else {
                serverPlayer.sendMessage(
                        new TranslationTextComponent("message.theunseen.curse_already_active")
                                .withStyle(TextFormatting.RED),
                        Util.NIL_UUID
                );
                player.getCooldowns().addCooldown(this, 40);
                return ActionResult.fail(stack);
            }
        }

        // ПКМ (кулдаун 30 сек + расход прочности): тёмная волна отталкивает ближайших монстров и замедляет их
        List<LivingEntity> hostiles = serverWorld.getEntitiesOfClass(
                LivingEntity.class,
                serverPlayer.getBoundingBox().inflate(SHOCKWAVE_RADIUS),
                mob -> mob.isAlive()
                        && (mob instanceof IMob)
                        && !(mob instanceof HorrorGodEntity)
                        && (!(mob instanceof UnseenEntity) || ((UnseenEntity) mob).isAggressiveMode())
                        && mob.distanceToSqr(serverPlayer) <= SHOCKWAVE_RADIUS * SHOCKWAVE_RADIUS
        );

        for (LivingEntity hostile : hostiles) {
            Vector3d away = hostile.position().subtract(serverPlayer.position());
            double hSq = away.x * away.x + away.z * away.z;
            if (!Double.isFinite(hSq) || hSq < 1.0E-6D) {
                continue;
            }
            double invLen = 1.0D / Math.sqrt(hSq);
            double vx = Math.max(-2.5D, Math.min(2.5D, away.x * invLen * 1.65D));
            double vz = Math.max(-2.5D, Math.min(2.5D, away.z * invLen * 1.65D));
            if (Double.isFinite(vx) && Double.isFinite(vz)) {
                hostile.setDeltaMovement(vx, 0.55D, vz);
                hostile.hurtMarked = true;
            }
            hostile.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 2, false, true));
        }

        serverWorld.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                serverPlayer.getX(), serverPlayer.getY() + 1.0D, serverPlayer.getZ(),
                40, 3.0D, 0.6D, 3.0D, 0.15D
        );
        serverWorld.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                serverPlayer.getX(), serverPlayer.getY() + 1.2D, serverPlayer.getZ(),
                35, 3.2D, 0.8D, 3.2D, 0.12D
        );
        serverWorld.playSound(
                null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                ModSounds.EYE_ACTIVATE.get(), SoundCategory.PLAYERS, 1.8F, 0.95F
        );

        player.getCooldowns().addCooldown(this, ACTIVE_COOLDOWN_TICKS);
        if (!serverPlayer.isCreative()) {
            stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
        }
        return ActionResult.sidedSuccess(stack, false);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eye_of_horror_god.passive")
                .withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eye_of_horror_god.active")
                .withStyle(TextFormatting.DARK_RED));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eye_of_horror_god.shift")
                .withStyle(TextFormatting.DARK_PURPLE));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.eye_of_horror_god.lore")
                .withStyle(TextFormatting.DARK_GRAY, TextFormatting.ITALIC));
    }
}
