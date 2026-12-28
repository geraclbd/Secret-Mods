package com.theunseen.client.gui.menu;

import com.theunseen.config.ModConfig;
import com.theunseen.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Smooth atmospheric audio engine for the cinematic horror menus:
 * - Crossfades stereo ambient loops per environment, scaled by ModConfig.getAmbientVolume().
 * - Silences vanilla main-menu music cleanly while custom menus are active.
 * - Schedules rare subtle whisper/footstep cues every 30-48 seconds.
 * - Plays subtle hover/click UI feedback and releases everything on world entry or reload.
 */
@OnlyIn(Dist.CLIENT)
public final class MenuAudioController {

    private static final float BASE_AMBIENT_VOLUME = 0.42F;
    private static final float FADE_IN_STEP = 0.012F;
    private static final float FADE_OUT_STEP = 0.022F;
    private static final Random RNG = new Random();

    @Nullable
    private static MenuAmbientSound activeLoop = null;
    @Nullable
    private static SoundEvent activeEvent = null;
    private static int activeTicks = 0;
    private static int nextCueTicks = 600 + RNG.nextInt(360);
    private static int retryCooldown = 0;

    private MenuAudioController() {
    }

    public static void tick(Minecraft mc, MenuEnvironment env) {
        if (mc == null || mc.getSoundManager() == null) {
            return;
        }
        // Immediately silence menu ambience if a world is loaded
        if (mc.level != null) {
            stopAll(mc);
            return;
        }

        // Stop cheerful vanilla menu music while custom horror menu is open
        if (mc.getMusicManager() != null) {
            mc.getMusicManager().stopPlaying();
        }
        mc.getSoundManager().stop(null, SoundCategory.MUSIC);

        if (retryCooldown > 0) {
            retryCooldown--;
        }

        float targetVol = MathHelper.clamp(BASE_AMBIENT_VOLUME * (float) ModConfig.getAmbientVolume(), 0.0F, 1.0F);
        if (targetVol <= 0.005F) {
            if (activeLoop != null) {
                activeLoop.beginFadeOut();
                if (activeLoop.isStopped() || !mc.getSoundManager().isActive(activeLoop)) {
                    mc.getSoundManager().stop(activeLoop);
                    activeLoop = null;
                    activeEvent = null;
                    activeTicks = 0;
                }
            }
            return;
        }

        SoundEvent desired = env.getAmbientSound();

        // Already playing desired ambient loop
        if (activeLoop != null && !activeLoop.isStopped() && desired == activeEvent) {
            activeTicks++;
            if (activeTicks > 20 && !mc.getSoundManager().isActive(activeLoop)) {
                activeLoop.forceStop();
                mc.getSoundManager().stop(activeLoop);
                activeLoop = null;
                activeEvent = null;
                activeTicks = 0;
                retryCooldown = 25;
                return;
            }
            activeLoop.setTargetVolume(targetVol);
        } else if (activeLoop != null && !activeLoop.isStopped()) {
            // Smooth crossfade out old environment loop before starting new one
            activeLoop.beginFadeOut();
            if (!activeLoop.isDoneFading() && mc.getSoundManager().isActive(activeLoop)) {
                return;
            }
            activeLoop.forceStop();
            mc.getSoundManager().stop(activeLoop);
            activeLoop = null;
            activeEvent = null;
            activeTicks = 0;
        } else if (retryCooldown <= 0) {
            MenuAmbientSound next = new MenuAmbientSound(desired, targetVol);
            activeLoop = next;
            activeEvent = desired;
            activeTicks = 0;
            retryCooldown = 25;
            mc.getSoundManager().play(next);
        }

        // Subtle atmospheric cues (whisper or distant footstep every 30-48s)
        if (--nextCueTicks <= 0) {
            nextCueTicks = 600 + RNG.nextInt(360);
            float cueVol = MathHelper.clamp(0.14F * (float) ModConfig.getAmbientVolume(), 0.0F, 0.35F);
            if (cueVol > 0.01F) {
                SoundEvent cue = RNG.nextBoolean() ? ModSounds.WHISPER.get() : ModSounds.FOOTSTEP_ANOMALY.get();
                mc.getSoundManager().play(SimpleSound.forUI(cue, 0.72F + RNG.nextFloat() * 0.16F, cueVol));
            }
        }
    }

    public static void playHoverSound(@Nullable Minecraft mc) {
        if (mc == null || mc.getSoundManager() == null) {
            return;
        }
        float vol = MathHelper.clamp(0.18F * (float) Math.max(0.25D, ModConfig.getAmbientVolume()), 0.0F, 0.30F);
        if (vol > 0.01F) {
            mc.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 1.55F, vol * 0.45F));
        }
    }

    public static void playClickSound(@Nullable Minecraft mc) {
        if (mc == null || mc.getSoundManager() == null) {
            return;
        }
        mc.getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 0.78F, 0.42F));
    }

    public static void playEnvironmentSwitchSound(@Nullable Minecraft mc) {
        if (mc == null || mc.getSoundManager() == null) {
            return;
        }
        float vol = MathHelper.clamp(0.20F * (float) ModConfig.getAmbientVolume(), 0.0F, 0.35F);
        if (vol > 0.01F) {
            mc.getSoundManager().play(SimpleSound.forUI(ModSounds.EYE_ACTIVATE.get(), 0.72F, vol));
        }
    }

    public static void stopAll(@Nullable Minecraft mc) {
        if (activeLoop != null) {
            activeLoop.forceStop();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().stop(activeLoop);
            }
            activeLoop = null;
            activeEvent = null;
        }
        activeTicks = 0;
        retryCooldown = 0;
        nextCueTicks = 600 + RNG.nextInt(360);
    }

    private static final class MenuAmbientSound extends TickableSound {
        private float targetVolume;
        private boolean fadingOut = false;

        private MenuAmbientSound(SoundEvent event, float targetVolume) {
            super(event, SoundCategory.AMBIENT);
            this.looping = true;
            this.delay = 0;
            this.volume = 0.01F;
            this.pitch = 0.96F;
            this.x = 0.0D;
            this.y = 0.0D;
            this.z = 0.0D;
            this.relative = true;
            this.attenuation = ISound.AttenuationType.NONE;
            this.targetVolume = MathHelper.clamp(targetVolume, 0.0F, 1.0F);
        }

        private void setTargetVolume(float vol) {
            this.fadingOut = false;
            this.targetVolume = MathHelper.clamp(vol, 0.0F, 1.0F);
        }

        private void beginFadeOut() {
            this.fadingOut = true;
            this.targetVolume = 0.0F;
        }

        private boolean isDoneFading() {
            return this.fadingOut && this.volume <= 0.025F;
        }

        private void forceStop() {
            this.stop();
        }

        @Override
        public void tick() {
            if (this.fadingOut) {
                this.volume = Math.max(0.0F, this.volume - FADE_OUT_STEP);
                if (this.volume <= 0.01F) {
                    this.stop();
                }
            } else if (this.volume < this.targetVolume) {
                this.volume = Math.min(this.targetVolume, this.volume + FADE_IN_STEP);
            } else if (this.volume > this.targetVolume) {
                this.volume = Math.max(this.targetVolume, this.volume - FADE_IN_STEP);
            }
        }
    }
}
