package com.theunseen.client.nightfall;

import com.theunseen.TheUnseenMod;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NightfallClientEvents {

    private static boolean wasAttackDown = false;

    private NightfallClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) {
            return;
        }

        NightfallClientState.prevRecoilKick = NightfallClientState.recoilKick;
        NightfallClientState.prevAdsProgress = NightfallClientState.adsProgress;
        NightfallClientState.prevSprintBlend = NightfallClientState.sprintBlend;

        NightfallClientState.recoilKick *= 0.58F;
        if (NightfallClientState.recoilKick < 0.01F) {
            NightfallClientState.recoilKick = 0.0F;
        }
        NightfallClientState.spreadBloom *= 0.80F;
        if (NightfallClientState.spreadBloom < 0.01F) {
            NightfallClientState.spreadBloom = 0.0F;
        }

        // Smooth camera recoil pitch kick & recovery
        if (NightfallClientState.cameraRecoilRemaining > 0.02F) {
            float apply = NightfallClientState.cameraRecoilRemaining * 0.42F;
            mc.player.xRot = MathHelper.clamp(mc.player.xRot - apply, -90.0F, 90.0F);
            NightfallClientState.cameraRecoilRemaining -= apply;
        } else {
            NightfallClientState.cameraRecoilRemaining = 0.0F;
        }

        // Look-sway inertia
        float dy = mc.player.yRot - NightfallClientState.lastYaw;
        float dp = mc.player.xRot - NightfallClientState.lastPitch;
        NightfallClientState.lastYaw = mc.player.yRot;
        NightfallClientState.lastPitch = mc.player.xRot;
        NightfallClientState.swayYaw = MathHelper.clamp(NightfallClientState.swayYaw * 0.68F + dy * 0.35F, -8.0F, 8.0F);
        NightfallClientState.swayPitch = MathHelper.clamp(NightfallClientState.swayPitch * 0.68F + dp * 0.35F, -6.0F, 6.0F);

        if (NightfallClientState.muzzleFlashTicks > 0) {
            NightfallClientState.muzzleFlashTicks--;
        }
        if (NightfallClientState.muzzleLightPulseTicks > 0) {
            NightfallClientState.muzzleLightPulseTicks--;
        }
        if (NightfallClientState.hitmarkerTicks > 0) {
            NightfallClientState.hitmarkerTicks--;
        }
        if (NightfallClientState.animTicks > 0) {
            NightfallClientState.animTicks--;
        }
        if (NightfallClientState.reloading && NightfallClientState.reloadTicksLeft > 0) {
            NightfallClientState.reloadTicksLeft--;
        }
        if (NightfallClientState.clientFireCooldown > 0) {
            NightfallClientState.clientFireCooldown--;
        }

        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof NightfallWeaponItem)) {
            NightfallClientState.adsProgress = MathHelper.lerp(0.30F, NightfallClientState.adsProgress, 0.0F);
            NightfallClientState.sprintBlend = MathHelper.lerp(0.25F, NightfallClientState.sprintBlend, 0.0F);
            NightfallClientState.lastHeldWeaponId = "";
            NightfallClientState.reloading = false;
            NightfallClientState.reloadTicksLeft = 0;
            wasAttackDown = false;
            return;
        }
        NightfallWeaponItem item = (NightfallWeaponItem) held.getItem();
        if (!item.spec.id.equals(NightfallClientState.lastHeldWeaponId)) {
            NightfallClientState.lastHeldWeaponId = item.spec.id;
            NightfallClientState.reloading = false;
            NightfallClientState.reloadTicksLeft = 0;
            NightfallClientState.triggerCue(NightfallEffectCuePacket.ANIM_EQUIP, 0.0F, 12);
        }

        double speed = Math.sqrt(mc.player.getDeltaMovement().x * mc.player.getDeltaMovement().x
                + mc.player.getDeltaMovement().z * mc.player.getDeltaMovement().z);
        NightfallClientState.bobPhase += (speed > 0.03D) ? 0.24F : 0.045F;
        if (speed > 0.05D) {
            NightfallClientState.spreadBloom = Math.max(NightfallClientState.spreadBloom, Math.min(0.65F, (float) speed * 2.4F));
        }

        NightfallClientState.sprintBlend = MathHelper.lerp(0.24F, NightfallClientState.sprintBlend,
                mc.player.isSprinting() ? 1.0F : 0.0F);

        boolean wantsAds = mc.screen == null && mc.options.keyUse.isDown() && !NightfallClientState.reloading;
        NightfallClientState.adsProgress = MathHelper.lerp(0.28F, NightfallClientState.adsProgress, wantsAds ? 1.0F : 0.0F);

        // Strictly prevent firing while reloading (matches server rule!)
        boolean attackDown = (mc.screen == null && mc.options.keyAttack.isDown());
        if (attackDown && !NightfallClientState.reloading && NightfallClientState.clientFireCooldown <= 0) {
            boolean isAuto = NightfallWeaponItem.isAutoMode(held, item.spec);
            if (isAuto || !wasAttackDown) {
                NightfallClientState.clientFireCooldown = item.spec.fireIntervalTicks;
                ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_FIRE, ""));
            }
        }
        wasAttackDown = attackDown;
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (NightfallKeybinds.EXO_PULSE != null && NightfallKeybinds.EXO_PULSE.consumeClick()) {
            ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_EXO_PULSE, ""));
        }
        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        if (NightfallKeybinds.RELOAD != null && NightfallKeybinds.RELOAD.consumeClick()) {
            int action = NightfallWeaponItem.isJammed(held)
                    ? NightfallWeaponActionPacket.ACTION_UNJAM
                    : NightfallWeaponActionPacket.ACTION_RELOAD;
            ModNetworking.sendToServer(new NightfallWeaponActionPacket(action, ""));
        }
        if (NightfallKeybinds.FIRE_MODE != null && NightfallKeybinds.FIRE_MODE.consumeClick()) {
            ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_TOGGLE_MODE, ""));
        }
        if (NightfallKeybinds.INSPECT != null && NightfallKeybinds.INSPECT.consumeClick()) {
            ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_INSPECT, ""));
        }
        if (NightfallKeybinds.MELEE != null && NightfallKeybinds.MELEE.consumeClick()) {
            ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_MELEE, ""));
        }
    }

    @SubscribeEvent
    public static void onFovUpdate(FOVUpdateEvent event) {
        if (NightfallClientState.adsProgress > 0.05F) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                ItemStack held = mc.player.getMainHandItem();
                float zoom = 0.80F;
                if (!held.isEmpty() && held.getItem() instanceof NightfallWeaponItem) {
                    NightfallWeaponSpec spec = ((NightfallWeaponItem) held.getItem()).spec;
                    NightfallAttachment optic = NightfallWeaponItem.getAttachment(held, NightfallAttachment.Slot.OPTIC);
                    if (optic == NightfallAttachment.SCOPE || spec == NightfallWeaponSpec.NF308_SENTINEL) {
                        zoom = 0.38F;
                    } else if (optic == NightfallAttachment.REFLEX) {
                        zoom = 0.72F;
                    }
                }
                event.setNewfov(MathHelper.lerp(NightfallClientState.adsProgress, event.getFov(), event.getFov() * zoom));
            }
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        ItemStack held = event.getPlayer().getMainHandItem();
        if (!held.isEmpty() && held.getItem() instanceof NightfallWeaponItem) {
            PlayerModel<?> model = event.getRenderer().getModel();
            model.rightArmPose = BipedModel.ArmPose.CROSSBOW_HOLD;
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getWorld().isClientSide && event.getItemStack().getItem() instanceof NightfallWeaponItem) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        NightfallWeaponRenderer.onRenderHand(event);
    }

    @SubscribeEvent
    public static void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof NightfallWeaponItem) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        NightfallHudRenderer.render(
                Minecraft.getInstance(),
                event.getMatrixStack(),
                event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight(),
                event.getPartialTicks()
        );
    }
}
