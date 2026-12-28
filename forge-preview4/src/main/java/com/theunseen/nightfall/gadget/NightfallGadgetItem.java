package com.theunseen.nightfall.gadget;

import com.theunseen.entity.CeilingDwellerEntity;
import com.theunseen.entity.ThousandEyesEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorJournalData;
import com.theunseen.horror.RitualManager;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModSounds;
import com.theunseen.nightfall.combat.CreatureWeaknessEngine;
import com.theunseen.data.HorrorWorldData;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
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
 * Functional Nightfall tactical & anti-paranormal gadgets.
 * Every gadget executes real gameplay mechanics (no decorative stubs!).
 */
public class NightfallGadgetItem extends Item {

    public enum Kind {
        NIGHT_VISION_GOGGLES("night_vision_goggles"),
        THERMAL_VISOR("thermal_visor"),
        PARANORMAL_DETECTOR("paranormal_detector"),
        UV_FLASHLIGHT("uv_flashlight"),
        TACTICAL_FLASHLIGHT("tactical_flashlight"),
        TACTICAL_RADIO("tactical_radio"),
        MOTION_SENSOR("motion_sensor"),
        PORTABLE_RADAR("portable_radar"),
        MEDKIT("medkit"),
        PROTECTIVE_GOGGLES("protective_goggles"),
        GAS_MASK("gas_mask"),
        ENTITY_SCANNER("entity_scanner");

        public final String id;

        Kind(String id) {
            this.id = id;
        }
    }

    public final Kind kind;

    public NightfallGadgetItem(Kind kind, Item.Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide) {
            if (this.kind == Kind.THERMAL_VISOR) {
                com.theunseen.network.ClientPacketBridge.dispatchToggleNightfallThermal();
            }
            return ActionResult.sidedSuccess(stack, true);
        }
        if (!(player instanceof ServerPlayerEntity)) {
            return ActionResult.pass(stack);
        }
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        ServerWorld sw = sp.getLevel();

        switch (this.kind) {
            case NIGHT_VISION_GOGGLES: {
                boolean on = !stack.getOrCreateTag().getBoolean("Active");
                stack.getOrCreateTag().putBoolean("Active", on);
                if (on) {
                    sp.addEffect(new EffectInstance(Effects.NIGHT_VISION, 20 * 90, 0, false, false));
                } else {
                    sp.removeEffect(Effects.NIGHT_VISION);
                }
                sp.displayClientMessage(new TranslationTextComponent(on ? "hud.theunseen.gadget_on" : "hud.theunseen.gadget_off")
                        .withStyle(on ? TextFormatting.GREEN : TextFormatting.GRAY), true);
                break;
            }
            case THERMAL_VISOR: {
                boolean on = !stack.getOrCreateTag().getBoolean("Active");
                stack.getOrCreateTag().putBoolean("Active", on);
                sp.displayClientMessage(new TranslationTextComponent(on ? "hud.theunseen.thermal_on" : "hud.theunseen.thermal_off")
                        .withStyle(on ? TextFormatting.GOLD : TextFormatting.GRAY), true);
                break;
            }
            case PARANORMAL_DETECTOR:
            case PORTABLE_RADAR:
            case MOTION_SENSOR: {
                double range = (this.kind == Kind.PARANORMAL_DETECTOR) ? 36.0D : (this.kind == Kind.PORTABLE_RADAR ? 32.0D : 20.0D);
                List<LivingEntity> found = sw.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(range),
                        e -> e != sp && e.isAlive() && (this.kind == Kind.MOTION_SENSOR || HorrorEventHandler.isHorrorEntity(e)));
                if (found.isEmpty()) {
                    sp.displayClientMessage(new TranslationTextComponent("message.theunseen.detector_clear").withStyle(TextFormatting.GRAY), true);
                } else {
                    LivingEntity closest = found.get(0);
                    double dist = closest.distanceTo(sp);
                    // Intentionally imperfect approximate bearing + distance band (keeps horror tension!)
                    int band = Math.max(5, ((int) Math.round(dist / 5.0D)) * 5);
                    String dir = approxDirection(sp, closest);
                    sp.displayClientMessage(new TranslationTextComponent("message.theunseen.detector_ping", band, dir)
                            .withStyle(TextFormatting.YELLOW), true);
                    sw.playSound(null, sp.getX(), sp.getY() + 1.0D, sp.getZ(),
                            ModSounds.DETECTOR_PING.get(), SoundCategory.PLAYERS, 0.85F, 0.9F + sw.random.nextFloat() * 0.25F);
                }
                sp.getCooldowns().addCooldown(this, 30);
                break;
            }
            case UV_FLASHLIGHT:
            case TACTICAL_FLASHLIGHT: {
                Vector3d eye = sp.getEyePosition(1.0F);
                Vector3d look = sp.getLookAngle();
                List<LivingEntity> targets = sw.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(14.0D),
                        e -> e != sp && e.isAlive() && HorrorEventHandler.isHorrorEntity(e));
                int hit = 0;
                for (LivingEntity t : targets) {
                    Vector3d to = t.getEyePosition(1.0F).subtract(eye).normalize();
                    if (to.dot(look) > 0.72D) {
                        hit++;
                        if (this.kind == Kind.UV_FLASHLIGHT && (t instanceof UnseenEntity || t instanceof ThousandEyesEntity)) {
                            t.hurt(DamageSource.MAGIC, 6.0F);
                            t.addEffect(new EffectInstance(Effects.GLOWING, 80, 0, false, false));
                        }
                        if (t instanceof CeilingDwellerEntity || t instanceof ThousandEyesEntity) {
                            t.addEffect(new EffectInstance(Effects.BLINDNESS, 60, 0, false, true));
                            t.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, true));
                        }
                    }
                }
                sw.playSound(null, sp.getX(), sp.getY() + 1.2D, sp.getZ(),
                        ModSounds.GRENADE_FLASH.get(), SoundCategory.PLAYERS, 0.55F, 1.5F);
                sp.displayClientMessage(new TranslationTextComponent("message.theunseen.flashlight_hits", hit)
                        .withStyle(TextFormatting.AQUA), true);
                sp.getCooldowns().addCooldown(this, 40);
                break;
            }
            case TACTICAL_RADIO: {
                int day = HorrorEventHandler.getEffectiveProgressionDay(sw);
                String key = day >= 20 ? "message.theunseen.radio_d20" : (day >= 15 ? "message.theunseen.radio_d15" : (day >= 10 ? "message.theunseen.radio_d10" : "message.theunseen.radio_d1"));
                sp.sendMessage(new TranslationTextComponent(key).withStyle(TextFormatting.GREEN, TextFormatting.ITALIC), Util.NIL_UUID);
                sw.playSound(null, sp.getX(), sp.getY() + 1.2D, sp.getZ(), ModSounds.RADIO_STATIC_1.get(), SoundCategory.PLAYERS, 0.85F, 1.0F);
                sp.getCooldowns().addCooldown(this, 60);
                break;
            }
            case MEDKIT: {
                sp.heal(10.0F);
                sp.removeEffect(ModEffects.DREAD_PARALYSIS.get());
                sp.removeEffect(Effects.POISON);
                sp.removeEffect(Effects.WEAKNESS);
                stack.hurtAndBreak(1, sp, p -> p.broadcastBreakEvent(hand));
                sp.getCooldowns().addCooldown(this, 80);
                break;
            }
            case PROTECTIVE_GOGGLES: {
                sp.removeEffect(Effects.BLINDNESS);
                sp.addEffect(new EffectInstance(Effects.NIGHT_VISION, 20 * 15, 0, false, false));
                sp.getCooldowns().addCooldown(this, 100);
                break;
            }
            case GAS_MASK: {
                sp.removeEffect(Effects.POISON);
                sp.removeEffect(Effects.CONFUSION);
                sp.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 20 * 15, 0, false, false));
                sp.getCooldowns().addCooldown(this, 100);
                break;
            }
            case ENTITY_SCANNER: {
                Vector3d eye = sp.getEyePosition(1.0F);
                Vector3d look = sp.getLookAngle();
                LivingEntity scanned = null;
                double bestDot = 0.88D;
                for (LivingEntity e : sw.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(24.0D),
                        en -> en != sp && en.isAlive() && HorrorEventHandler.isHorrorEntity(en))) {
                    double dot = e.getEyePosition(1.0F).subtract(eye).normalize().dot(look);
                    if (dot > bestDot) {
                        bestDot = dot;
                        scanned = e;
                    }
                }
                if (scanned != null) {
                    HorrorWorldData data = HorrorWorldData.get(sw);
                    if (scanned instanceof AbstractAdvancedHorrorEntity) {
                        int bit = HorrorJournalData.advancedEntityBit(((AbstractAdvancedHorrorEntity) scanned).getHorrorId());
                        if (bit >= 0) {
                            data.unlockAdvancedJournalBit(sp.getUUID(), bit);
                            RitualManager.syncJournal(sp, data, false);
                        }
                    }
                    sp.sendMessage(new TranslationTextComponent("message.theunseen.scanner_result",
                            scanned.getDisplayName(),
                            new TranslationTextComponent(CreatureWeaknessEngine.getWeaknessKey(scanned)))
                            .withStyle(TextFormatting.AQUA), Util.NIL_UUID);
                    sw.playSound(null, sp.getX(), sp.getY() + 1.2D, sp.getZ(), ModSounds.DETECTOR_PING.get(), SoundCategory.PLAYERS, 1.0F, 1.35F);
                } else {
                    sp.displayClientMessage(new TranslationTextComponent("message.theunseen.scanner_none").withStyle(TextFormatting.GRAY), true);
                }
                sp.getCooldowns().addCooldown(this, 45);
                break;
            }
            default:
                break;
        }
        return ActionResult.sidedSuccess(stack, false);
    }

    private static String approxDirection(PlayerEntity p, LivingEntity target) {
        double dx = target.getX() - p.getX();
        double dz = target.getZ() - p.getZ();
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? "E" : "W";
        }
        return dz > 0 ? "S" : "N";
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.gadget." + this.kind.id).withStyle(TextFormatting.GRAY));
    }
}
