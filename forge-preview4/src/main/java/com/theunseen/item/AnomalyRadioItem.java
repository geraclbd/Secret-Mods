package com.theunseen.item;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Аналоговый ЭМП-Радиоприёмник:
 * - Переключается Shift+ПКМ (вкл/выкл сохраняется в NBT "RadioActive");
 * - Когда включён в хотбаре, трещит 3 градациями интенсивности при приближении ужасов в радиусе 42 блоков.
 */
public class AnomalyRadioItem extends Item {

    private static final String NBT_ACTIVE = "RadioActive";
    private static final double DETECT_RANGE = 42.0D;

    public AnomalyRadioItem(Properties properties) {
        super(properties);
    }

    public static boolean isRadioActive(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_ACTIVE);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return ActionResult.pass(stack);
        }
        if (world.isClientSide) {
            return ActionResult.success(stack);
        }
        boolean next = !isRadioActive(stack);
        stack.getOrCreateTag().putBoolean(NBT_ACTIVE, next);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LEVER_CLICK, SoundCategory.PLAYERS, 0.7F, next ? 1.35F : 0.75F);
        player.displayClientMessage(
                new TranslationTextComponent(next ? "message.theunseen.radio_on" : "message.theunseen.radio_off")
                        .withStyle(next ? TextFormatting.GOLD : TextFormatting.GRAY),
                true
        );
        return ActionResult.consume(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isClientSide || !(world instanceof ServerWorld) || !(entity instanceof ServerPlayerEntity)) {
            return;
        }
        if (!isRadioActive(stack)) {
            return;
        }
        // Работает только в хотбаре (слоты 0..8) или активной/второй руке
        ServerPlayerEntity sp = (ServerPlayerEntity) entity;
        boolean inHotbar = (itemSlot >= 0 && itemSlot < 9) || isSelected || sp.getOffhandItem() == stack;
        if (!inHotbar || world.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if ((sp.tickCount % 22) != 0) {
            return;
        }

        ServerWorld sw = (ServerWorld) world;
        AxisAlignedBB box = sp.getBoundingBox().inflate(DETECT_RANGE);
        List<LivingEntity> horrors = sw.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> e.isAlive() && (e instanceof UnseenEntity || e instanceof FrenziedEntity || e instanceof HorrorGodEntity)
        );
        if (horrors.isEmpty()) {
            return;
        }

        double bestSq = DETECT_RANGE * DETECT_RANGE + 1.0D;
        for (LivingEntity h : horrors) {
            double dSq = sp.distanceToSqr(h);
            if (dSq < bestSq) {
                bestSq = dSq;
            }
        }
        double dist = Math.sqrt(bestSq);
        if (dist > DETECT_RANGE) {
            return;
        }

        SoundEvent staticSound;
        float vol;
        float pitch;
        if (dist < 14.0D) {
            staticSound = ModSounds.RADIO_STATIC_3.get();
            vol = 0.95F;
            pitch = 1.08F;
        } else if (dist < 28.0D) {
            staticSound = ModSounds.RADIO_STATIC_2.get();
            vol = 0.72F;
            pitch = 1.0F;
        } else {
            staticSound = ModSounds.RADIO_STATIC_1.get();
            vol = 0.50F;
            pitch = 0.92F;
        }

        HorrorEventHandler.playPrivateSound(
                sp, staticSound, SoundCategory.PLAYERS,
                sp.getX(), sp.getY() + 1.0D, sp.getZ(), vol, pitch
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        boolean active = isRadioActive(stack);
        tooltip.add(new TranslationTextComponent(active ? "tooltip.theunseen.radio_status_on" : "tooltip.theunseen.radio_status_off")
                .withStyle(active ? TextFormatting.GREEN : TextFormatting.DARK_GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.anomaly_radio").withStyle(TextFormatting.GOLD));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.anomaly_radio.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
