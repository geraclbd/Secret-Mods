package com.theunseen.client;

import com.theunseen.client.gui.FakeAdvancementToast;
import com.theunseen.client.gui.HorrorJournalScreen;
import com.theunseen.client.vfx.ClientIllusionRenderer;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.FakeAdvancementPacket;
import com.theunseen.network.packet.ForcedLookPacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import com.theunseen.network.packet.SyncJournalPacket;
import com.theunseen.network.packet.WorldIllusionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {
    }

    public static void handleSyncHorrorState(SyncHorrorStatePacket msg) {
        ClientHorrorState.currentDay = msg.currentDay;
        ClientHorrorState.iSeeYouActive = msg.iSeeYouActive;
        ClientHorrorState.distanceToEntity = msg.distanceToEntity;
        ClientHorrorState.isBehindYouPhase = msg.isBehindYouPhase;
        ClientHorrorState.nightmareActive = msg.nightmareActive;
        ClientHorrorState.parkourActive = msg.parkourActive;

        if (msg.screamerTicks > ClientHorrorState.screamerTicks) {
            ClientHorrorState.screamerTicks = msg.screamerTicks;
        }
        if (msg.screamerTicks > 0) {
            ClientHorrorState.glitchBurst = 1.0F;
        }
        if (msg.cameraShakeTicks > ClientHorrorState.cameraShakeTicks) {
            ClientHorrorState.cameraShakeTicks = msg.cameraShakeTicks;
        }
        if (msg.cameraShakeTicks > 0) {
            ClientHorrorState.traumaShake = Math.max(
                    ClientHorrorState.traumaShake,
                    Math.min(1.0F, msg.cameraShakeTicks / 10.0F)
            );
            ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.45F);
        }

        ClientHorrorState.windowTitleMode = msg.windowTitleMode;
        ClientHorrorState.muteVanillaMusic = msg.muteVanillaMusic;
        ClientHorrorState.curseCleared = msg.curseCleared;

        if (!msg.parkourActive) {
            ClientHorrorState.parkourFlashTicks = 0;
            ClientHorrorState.parkourFlashText = "";
        }
        if (msg.curseCleared) {
            ClientHorrorState.screamerTicks = 0;
            ClientHorrorState.cameraShakeTicks = 0;
            ClientHorrorState.forcedLookActive = false;
            ClientHorrorState.forcedLookRemainingTicks = 0;
            ClientHorrorState.traumaShake = 0.0F;
            ClientHorrorState.glitchBurst = 0.0F;
        }

        if (msg.parkourFlashText != null && !msg.parkourFlashText.isEmpty()) {
            ClientHorrorState.parkourFlashText = msg.parkourFlashText;
            ClientHorrorState.parkourFlashTicks = 24;
        }

        if (msg.muteVanillaMusic) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getMusicManager() != null) {
                mc.getMusicManager().stopPlaying();
            }
            if (mc.getSoundManager() != null) {
                mc.getSoundManager().stop(null, SoundCategory.MUSIC);
            }
        }
    }

    public static void handleForcedLook(ForcedLookPacket msg) {
        if (msg.durationTicks <= 0) {
            return;
        }
        int clamped = Math.max(4, Math.min(8, msg.durationTicks));
        ClientHorrorState.forcedLookActive = true;
        ClientHorrorState.forcedLookTargetX = msg.targetX;
        ClientHorrorState.forcedLookTargetY = msg.targetY;
        ClientHorrorState.forcedLookTargetZ = msg.targetZ;
        ClientHorrorState.forcedLookTotalTicks = clamped;
        ClientHorrorState.forcedLookRemainingTicks = clamped;
        ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, 0.70F);
        ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, 0.55F);
    }

    public static void handleFakeAdvancement(FakeAdvancementPacket msg) {
        if (msg == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null && mc.level != null && mc.getToasts() != null) {
            mc.getToasts().addToast(new FakeAdvancementToast(msg.title, msg.description));
        }
    }

    public static void handleCinematicCue(CinematicCuePacket msg) {
        if (msg == null) {
            return;
        }
        switch (msg.cueType) {
            case CinematicCuePacket.CUE_EYELID_DAMP:
                if (msg.durationTicks <= 0) {
                    ClientHorrorState.eyelidTicks = 0;
                    ClientHorrorState.eyelidMaxTicks = 1;
                    ClientHorrorState.eyelidIntensity = 0.0F;
                    ClientHorrorState.eyelidDampAudio = false;
                } else {
                    ClientHorrorState.eyelidMaxTicks = msg.durationTicks;
                    ClientHorrorState.eyelidTicks = msg.durationTicks;
                    ClientHorrorState.eyelidIntensity = msg.intensity;
                    ClientHorrorState.eyelidDampAudio = (msg.auxMode >= 1);
                }
                break;
            case CinematicCuePacket.CUE_GLITCH_BURST:
                ClientHorrorState.glitchBurst = Math.max(ClientHorrorState.glitchBurst, msg.intensity);
                ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, msg.intensity * 0.72F);
                break;
            case CinematicCuePacket.CUE_GUI_STALKER_FORCE:
                ClientHorrorState.guiStalkerForceTicks = Math.max(20, msg.durationTicks);
                break;
            case CinematicCuePacket.CUE_MOON_OVERRIDE:
                ClientHorrorState.moonOverrideMode = msg.auxMode;
                ClientHorrorState.moonOverrideTicks = (msg.auxMode == 0) ? 0 : Math.max(0, msg.durationTicks);
                break;
            case CinematicCuePacket.CUE_SCREAMER_VARIANT:
                ClientHorrorState.screamerVariant = Math.max(0, Math.min(2, msg.auxMode));
                ClientHorrorState.screamerVariantTicks = Math.max(10, msg.durationTicks);
                break;
            case CinematicCuePacket.CUE_ABSOLUTE_SILENCE:
                if (msg.auxMode == CinematicCuePacket.AUX_FARM_ILLUSION) {
                    FarmIllusion.beginFarmIllusion(msg.durationTicks);
                } else if (msg.durationTicks == 0) {
                    FarmIllusion.clearFarmIllusion();
                }
                ClientHorrorState.absoluteSilenceTicks = Math.max(0, msg.durationTicks);
                ClientHorrorState.absoluteSilenceStrength = msg.intensity;
                break;
            case CinematicCuePacket.CUE_COLOSSUS_TREMOR:
                ClientHorrorState.traumaShake = Math.max(ClientHorrorState.traumaShake, msg.intensity * 0.65F);
                ClientHorrorState.cameraShakeTicks = Math.max(ClientHorrorState.cameraShakeTicks, Math.min(40, msg.durationTicks));
                break;
            case CinematicCuePacket.CUE_DAY21_SKY:
                ClientHorrorState.day21Active = (msg.auxMode >= 1);
                if (msg.auxMode >= 1) {
                    ClientHorrorState.moonOverrideMode = 3;
                    ClientHorrorState.moonOverrideTicks = Math.max(ClientHorrorState.moonOverrideTicks, msg.durationTicks);
                } else if (ClientHorrorState.moonOverrideMode == 3) {
                    ClientHorrorState.moonOverrideMode = 0;
                    ClientHorrorState.moonOverrideTicks = 0;
                }
                break;
            default:
                break;
        }
    }

    public static void handleSyncJournal(SyncJournalPacket msg) {
        if (msg == null) {
            return;
        }
        ClientHorrorState.journalUnlockedMask = msg.unlockedMask;
        ClientHorrorState.advancedJournalMask = msg.advancedUnlockedMask;
        ClientHorrorState.sanity = msg.sanity;
        ClientHorrorState.endingUnlockedMask = msg.endingMask;
        ClientHorrorState.ngPlusCycle = msg.ngPlusCycle;
        if (msg.openScreen) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
                mc.setScreen(new HorrorJournalScreen(mc.screen));
            }
        }
    }

    public static void handleWorldIllusion(WorldIllusionPacket msg) {
        ClientIllusionRenderer.addFromPacket(msg);
    }
}
