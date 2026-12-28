package com.theunseen.item;

import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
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
 * Фонарь Бездны:
 * - Пассивный иммунитет к DreadParalysisEffect в основной или второй руке;
 * - Клиентская подсветка скрытых UnseenEntity багровым контуром в радиусе 24 блоков (RenderWorldLastEvent);
 * - ПКМ: изгоняющий импульс раз в 30 сек (600 тиков).
 */
public class AbyssalLanternItem extends Item {

    private static final double BANISH_RADIUS = 18.0D;
    private static final int PULSE_COOLDOWN_TICKS = 600;

    public AbyssalLanternItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isClientSide || !(entity instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity sp = (ServerPlayerEntity) entity;
        boolean held = isSelected || sp.getOffhandItem() == stack;
        if (held && (sp.tickCount % 10 == 0) && sp.hasEffect(ModEffects.DREAD_PARALYSIS.get())) {
            sp.removeEffect(ModEffects.DREAD_PARALYSIS.get());
        }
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
        double cx = sp.getX();
        double cy = sp.getY() + 1.0D;
        double cz = sp.getZ();

        AxisAlignedBB box = sp.getBoundingBox().inflate(BANISH_RADIUS);
        for (UnseenEntity u : sw.getEntitiesOfClass(UnseenEntity.class, box, UnseenEntity::isAlive)) {
            if (u.isStalkingMode() || u.isCreepingMode() || u.isHallucinationMode()) {
                u.vanishWithSmoke(false);
            } else {
                repel(u, cx, cz, 1.35D);
                u.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 90, 2, false, true));
            }
        }
        for (FrenziedEntity f : sw.getEntitiesOfClass(FrenziedEntity.class, box, FrenziedEntity::isAlive)) {
            f.interruptFrenzyRush(80);
            repel(f, cx, cz, 1.55D);
        }

        sp.removeEffect(ModEffects.DREAD_PARALYSIS.get());
        sp.removeEffect(Effects.BLINDNESS);

        sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 28, 1.4D, 0.8D, 1.4D, 0.08D);
        sw.sendParticles(ModParticles.BLOOD_MIST.get(), cx, cy, cz, 24, 1.8D, 0.7D, 1.8D, 0.06D);
        sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.PLAYERS, 2.0F, 1.25F);

        sp.getCooldowns().addCooldown(this, PULSE_COOLDOWN_TICKS);
        return ActionResult.consume(stack);
    }

    private static void repel(Entity entity, double cx, double cz, double power) {
        Vector3d away = new Vector3d(entity.getX() - cx, 0.0D, entity.getZ() - cz);
        double lenSq = away.lengthSqr();
        if (lenSq > 1.0E-6D) {
            double inv = 1.0D / Math.sqrt(lenSq);
            entity.setDeltaMovement(away.x * inv * power, 0.42D, away.z * inv * power);
            entity.hurtMarked = true;
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.abyssal_lantern").withStyle(TextFormatting.LIGHT_PURPLE));
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.abyssal_lantern.lore").withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
    }
}
