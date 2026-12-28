package com.theunseen.client.nightfall.anim;

import com.theunseen.client.nightfall.NightfallClientState;
import com.theunseen.client.nightfall.model.AbstractNightfallWeaponModel;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Multi-channel procedural + keyframed animation solver for all 9 NIGHTFALL weapon archetypes.
 * Zero per-frame heap allocations — writes directly into reusable Pose buffers.
 */
@OnlyIn(Dist.CLIENT)
public final class NightfallAnimController {

    public static final class Pose {
        public float rootX, rootY, rootZ;
        public float rootRx, rootRy, rootRz;
        public float lHandDx, lHandDy, lHandDz;
        public float rHandDx, rHandDy, rHandDz;
    }

    public static final Pose POSE = new Pose();

    private NightfallAnimController() {
    }

    private static float bell(float p) {
        return MathHelper.sin(MathHelper.clamp(p, 0.0F, 1.0F) * (float) Math.PI);
    }

    private static float smoothWindow(float p, float start, float peakStart, float peakEnd, float end) {
        if (p <= start || p >= end) {
            return 0.0F;
        }
        if (p < peakStart) {
            float t = (p - start) / Math.max(0.001F, peakStart - start);
            return t * t * (3.0F - 2.0F * t);
        }
        if (p <= peakEnd) {
            return 1.0F;
        }
        float t = (end - p) / Math.max(0.001F, end - peakEnd);
        return t * t * (3.0F - 2.0F * t);
    }

    public static void solve(AbstractClientPlayerEntity player, ItemStack stack,
                             AbstractNightfallWeaponModel model, float partialTicks) {
        model.resetDynamicPose();

        // Zero pose buffer
        POSE.rootX = 0.0F; POSE.rootY = 0.0F; POSE.rootZ = 0.0F;
        POSE.rootRx = 0.0F; POSE.rootRy = 0.0F; POSE.rootRz = 0.0F;
        POSE.lHandDx = 0.0F; POSE.lHandDy = 0.0F; POSE.lHandDz = 0.0F;
        POSE.rHandDx = 0.0F; POSE.rHandDy = 0.0F; POSE.rHandDz = 0.0F;

        float ads = MathHelper.lerp(partialTicks, NightfallClientState.prevAdsProgress, NightfallClientState.adsProgress);
        float recoil = MathHelper.lerp(partialTicks, NightfallClientState.prevRecoilKick, NightfallClientState.recoilKick);
        float sprint = MathHelper.lerp(partialTicks, NightfallClientState.prevSprintBlend, NightfallClientState.sprintBlend);

        // 1. Base FPS offset + ADS alignment (auto-adjusts optic height!)
        float opticYOff = 0.0F;
        NightfallAttachment optic = NightfallWeaponItem.getAttachment(stack, NightfallAttachment.Slot.OPTIC);
        if (optic == NightfallAttachment.SCOPE) {
            opticYOff = -0.095F;
        } else if (optic == NightfallAttachment.REFLEX) {
            opticYOff = -0.065F;
        }

        POSE.rootX = MathHelper.lerp(ads, model.fpOffX, 0.0F);
        POSE.rootY = MathHelper.lerp(ads, model.fpOffY, MathHelper.clamp((model.adsY * 0.0625F * model.fpScale) + opticYOff, -0.22F, -0.02F));
        POSE.rootZ = MathHelper.lerp(ads, model.fpOffZ, model.fpOffZ + 0.09F);

        // 2. Idle breathing + walk bob + look inertia lag
        float swayScale = 1.0F - ads * 0.80F;
        float bob = NightfallClientState.bobPhase;
        float speed = Math.min(1.0F, MathHelper.sqrt((float) (player.getDeltaMovement().x * player.getDeltaMovement().x
                + player.getDeltaMovement().z * player.getDeltaMovement().z)) * 4.2F);
        POSE.rootX += (MathHelper.cos(bob) * 0.012F * (0.35F + speed) + NightfallClientState.swayYaw * 0.004F) * swayScale;
        POSE.rootY += (Math.abs(MathHelper.sin(bob)) * 0.014F * (0.25F + speed) - NightfallClientState.swayPitch * 0.004F) * swayScale;
        POSE.rootRy += -NightfallClientState.swayYaw * 0.35F * swayScale;
        POSE.rootRx += NightfallClientState.swayPitch * 0.25F * swayScale;

        // 3. Sprint stance (archetype-distinct!)
        if (sprint > 0.01F && ads < 0.25F && !NightfallClientState.reloading) {
            float sp = sprint * (1.0F - ads);
            if (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.PISTOL) {
                POSE.rootY -= 0.14F * sp;
                POSE.rootRx += 28.0F * sp; // high-ready / low-ready pistol tuck
                POSE.rootRz -= 12.0F * sp;
            } else if (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.LMG_BELT) {
                POSE.rootX -= 0.10F * sp;
                POSE.rootY -= 0.10F * sp;
                POSE.rootRy += 34.0F * sp;
                POSE.rootRx -= 10.0F * sp;
            } else {
                POSE.rootX -= 0.08F * sp;
                POSE.rootY -= 0.08F * sp;
                POSE.rootRy += 26.0F * sp;
                POSE.rootRx -= 16.0F * sp;
                POSE.rootRz += 10.0F * sp;
            }
        }

        // 4. Recoil spring (drives weapon root + reciprocating bolt/slide + trigger!)
        float rAmt = recoil * 0.26F;
        POSE.rootZ += rAmt * 0.22F;
        POSE.rootY += rAmt * 0.035F;
        POSE.rootRx += recoil * 3.8F;
        POSE.rootRz += MathHelper.sin(player.tickCount * 2.1F) * rAmt * 1.4F;
        model.trigger.z = Math.min(0.45F, rAmt * 0.9F);
        model.boltOrSlide.z = (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.PISTOL)
                ? Math.min(2.2F, recoil * 1.1F)
                : Math.min(1.6F, recoil * 0.72F);

        // Energy core continuous harmonic hum rotation on NF-X01 & NF-X02
        if (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.ENERGY_PULSE
                || model.archetype == AbstractNightfallWeaponModel.AnimArchetype.VOID_RIFLE) {
            float t = (player.tickCount + partialTicks);
            float pulseSpeed = (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.VOID_RIFLE) ? 0.22F : 0.14F;
            model.energyCore.y = MathHelper.sin(t * pulseSpeed) * 0.18F;
            model.energyCore.z = Math.min(1.4F, recoil * 0.55F);
        }

        // 5. Keyframed Action Channels (p: 0 -> 1 over duration)
        if (NightfallClientState.animTicks > 0 && NightfallClientState.animType != 0) {
            float p = 1.0F - ((NightfallClientState.animTicks - partialTicks) / Math.max(1.0F, NightfallClientState.animMaxTicks));
            p = MathHelper.clamp(p, 0.0F, 1.0F);
            float e = bell(p);

            switch (NightfallClientState.animType) {
                case NightfallEffectCuePacket.ANIM_EQUIP:
                    POSE.rootY -= (1.0F - p) * 0.36F;
                    POSE.rootRx -= (1.0F - p) * 34.0F;
                    POSE.rootRz += (1.0F - p) * 14.0F;
                    break;
                case NightfallEffectCuePacket.ANIM_MODE_SWITCH:
                    POSE.rootRz += e * 10.0F;
                    POSE.lHandDy += e * 1.2F;
                    POSE.lHandDz += e * 2.5F;
                    break;
                case NightfallEffectCuePacket.ANIM_RELOAD:
                case NightfallEffectCuePacket.ANIM_EMPTY_RELOAD:
                    solveReloadByArchetype(model, p, NightfallClientState.animType == NightfallEffectCuePacket.ANIM_EMPTY_RELOAD);
                    break;
                case NightfallEffectCuePacket.ANIM_BOLT_CYCLE:
                    solveBoltOrPump(model, p);
                    break;
                case NightfallEffectCuePacket.ANIM_JAM:
                    POSE.rootX += MathHelper.sin(p * 38.0F) * 0.022F;
                    POSE.rootRz += MathHelper.sin(p * 30.0F) * 7.0F;
                    break;
                case NightfallEffectCuePacket.ANIM_UNJAM: {
                    float rack = smoothWindow(p, 0.20F, 0.45F, 0.60F, 0.85F);
                    POSE.rootRz -= e * 26.0F;
                    POSE.rootY -= e * 0.08F;
                    model.boltOrSlide.z = rack * 2.4F;
                    POSE.lHandDy += rack * 1.8F;
                    POSE.lHandDz += rack * 3.8F;
                    break;
                }
                case NightfallEffectCuePacket.ANIM_MELEE:
                    POSE.rootZ -= e * 0.28F;
                    POSE.rootRy += e * 46.0F;
                    POSE.rootRx += e * 16.0F;
                    POSE.lHandDx -= e * 1.5F;
                    break;
                case NightfallEffectCuePacket.ANIM_INSPECT: {
                    float side = smoothWindow(p, 0.12F, 0.35F, 0.72F, 0.92F);
                    float flip = smoothWindow(p, 0.45F, 0.60F, 0.74F, 0.90F);
                    POSE.rootX -= side * 0.14F;
                    POSE.rootY += side * 0.05F;
                    POSE.rootRy -= side * 52.0F;
                    POSE.rootRz += side * 26.0F - flip * 42.0F;
                    POSE.lHandDy -= flip * 1.2F;
                    break;
                }
                default:
                    break;
            }
        }
    }

    private static void solveBoltOrPump(AbstractNightfallWeaponModel model, float p) {
        float w = smoothWindow(p, 0.12F, 0.42F, 0.58F, 0.88F);
        if (model.archetype == AbstractNightfallWeaponModel.AnimArchetype.SHOTGUN) {
            // Crisp shotgun pump pull back & forward
            model.boltOrSlide.z = w * 2.6F;
            POSE.rootRx += w * 6.5F;
            POSE.lHandDz += w * 2.6F;
        } else {
            // Sniper bolt lift, pull, push & lock
            POSE.rootRz += w * 18.0F;
            POSE.rootRx += w * 4.5F;
            model.boltOrSlide.zRot = w * 0.85F;
            model.boltOrSlide.z = smoothWindow(p, 0.25F, 0.48F, 0.62F, 0.80F) * 2.4F;
            POSE.rHandDy += w * 1.8F;
            POSE.rHandDz += w * 2.0F;
        }
    }

    private static void solveReloadByArchetype(AbstractNightfallWeaponModel model, float p, boolean empty) {
        float magOut = smoothWindow(p, 0.08F, 0.28F, 0.62F, 0.80F);
        float tilt = smoothWindow(p, 0.02F, 0.18F, 0.78F, 0.95F);
        float rack = empty ? smoothWindow(p, 0.72F, 0.82F, 0.89F, 0.98F) : 0.0F;

        switch (model.archetype) {
            case PISTOL:
                POSE.rootY -= tilt * 0.16F;
                POSE.rootRz += tilt * 24.0F;
                model.magazine.y = -magOut * 5.2F;
                model.magazine.z = magOut * 1.2F;
                POSE.lHandDy -= magOut * 4.2F;
                POSE.lHandDz += magOut * 2.0F;
                model.boltOrSlide.z = rack * 2.3F;
                break;
            case SHOTGUN:
                // Tilt shotgun and load shells into bottom port + rack pump
                POSE.rootY -= tilt * 0.14F;
                POSE.rootRz += tilt * 32.0F;
                float shellPulse = Math.abs(MathHelper.sin(p * 12.56F)) * magOut;
                model.magazine.x = -shellPulse * 1.6F;
                POSE.lHandDy -= shellPulse * 2.6F;
                POSE.lHandDz += shellPulse * 5.2F;
                model.boltOrSlide.z = rack * 2.8F;
                break;
            case SMG_TOP:
                // Signature top-mounted horizontal mag lift off & seat
                POSE.rootY -= tilt * 0.10F;
                POSE.rootRz -= tilt * 18.0F;
                model.magazine.y = magOut * 4.2F;
                model.magazine.x = -magOut * 1.8F;
                POSE.lHandDy += magOut * 3.8F;
                POSE.lHandDz += magOut * 2.4F;
                model.boltOrSlide.z = rack * 2.0F;
                break;
            case LMG_BELT:
                // Open top hinged feed cover -> drop heavy box -> seat -> slam cover shut!
                float coverOpen = smoothWindow(p, 0.04F, 0.18F, 0.72F, 0.86F);
                POSE.rootY -= tilt * 0.20F;
                POSE.rootRz += tilt * 16.0F;
                model.feedCover.xRot = coverOpen * 1.05F;
                model.feedCover.y = coverOpen * 0.8F;
                model.magazine.y = -smoothWindow(p, 0.20F, 0.40F, 0.56F, 0.70F) * 5.6F;
                POSE.lHandDy -= magOut * 4.5F;
                model.boltOrSlide.z = rack * 2.4F;
                break;
            case ENERGY_PULSE:
            case VOID_RIFLE:
                // Energy cell eject sideways/down + core dim/slide reset
                POSE.rootY -= tilt * 0.12F;
                POSE.rootRz += tilt * 22.0F;
                POSE.rootRy -= tilt * 12.0F;
                model.magazine.y = -magOut * 4.8F;
                model.magazine.x = -magOut * 2.2F;
                model.energyCore.y = -magOut * 0.65F;
                POSE.lHandDy -= magOut * 3.6F;
                POSE.lHandDx -= magOut * 1.8F;
                model.boltOrSlide.z = rack * 1.8F;
                break;
            case SNIPER_BOLT:
                POSE.rootY -= tilt * 0.18F;
                POSE.rootRz += tilt * 22.0F;
                model.magazine.y = -magOut * 4.6F;
                POSE.lHandDy -= magOut * 3.6F;
                model.boltOrSlide.zRot = rack * 0.85F;
                model.boltOrSlide.z = rack * 2.5F;
                break;
            case ASSAULT_AK:
                // Rock-and-lock AK mag tilt + AK right-side charging handle rack
                POSE.rootY -= tilt * 0.16F;
                POSE.rootRz += tilt * 26.0F;
                model.magazine.y = -magOut * 4.8F;
                model.magazine.xRot = -magOut * 0.48F;
                POSE.lHandDy -= magOut * 4.0F;
                model.boltOrSlide.z = rack * 2.5F;
                break;
            case ASSAULT_M4:
            default:
                // Crisp straight drop-free STANAG mag swap + bolt catch slap
                POSE.rootY -= tilt * 0.15F;
                POSE.rootRz += tilt * 20.0F;
                model.magazine.y = -magOut * 5.0F;
                POSE.lHandDy -= magOut * 4.2F;
                POSE.lHandDz += rack * 2.5F;
                model.boltOrSlide.z = rack * 2.0F;
                break;
        }
    }
}
