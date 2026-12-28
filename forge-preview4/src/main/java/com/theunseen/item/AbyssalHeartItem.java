package com.theunseen.item;

import com.theunseen.init.ModEffects;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class AbyssalHeartItem extends Item {

    private static final int COOLDOWN_TICKS = 20 * 45; // 45 seconds

    public AbyssalHeartItem(Properties properties) {
        super(properties);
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

        serverPlayer.removeEffect(ModEffects.DREAD_PARALYSIS.get());
        serverPlayer.removeEffect(Effects.BLINDNESS);
        serverPlayer.removeEffect(Effects.CONFUSION);

        serverPlayer.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 300, 1, false, true));
        serverPlayer.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 300, 1, false, true));
        serverPlayer.addEffect(new EffectInstance(Effects.ABSORPTION, 400, 1, false, true));

        serverWorld.sendParticles(
                ModParticles.SHADOW_SMOKE.get(),
                serverPlayer.getX(), serverPlayer.getY() + 1.0D, serverPlayer.getZ(),
                26, 0.7D, 0.8D, 0.7D, 0.05D
        );
        serverWorld.sendParticles(
                ModParticles.BLOOD_MIST.get(),
                serverPlayer.getX(), serverPlayer.getY() + 1.0D, serverPlayer.getZ(),
                22, 0.65D, 0.75D, 0.65D, 0.04D
        );
        serverWorld.playSound(
                null,
                serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                ModSounds.HEARTBEAT.get(),
                SoundCategory.PLAYERS,
                2.0F,
                0.72F
        );
        serverPlayer.sendMessage(
                new TranslationTextComponent("message.theunseen.abyssal_heart_pulse")
                        .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                Util.NIL_UUID
        );

        serverPlayer.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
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
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.abyssal_heart.active")
                .withStyle(TextFormatting.DARK_RED));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.abyssal_heart.lore")
                .withStyle(TextFormatting.DARK_GRAY, TextFormatting.ITALIC));
    }
}
