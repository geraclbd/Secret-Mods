package com.theunseen.client.audio;

import com.theunseen.client.ClientHorrorState;
import com.theunseen.config.ModConfig;
import com.theunseen.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

/**
 * Плавный клиентский контроллер длинных потоковых эмбиентов (stream: true, Stereo):
 * - Переключает дорожки по приоритету: Измерение Кошмара/Паркур -> Eye Moon -> Blood Moon -> Глубокая шахта/Близость ужаса.
 * - Плавно наращивает и затухает громкость без резких обрывов и корректно очищается при выходе из мира.
 */
@OnlyIn(Dist.CLIENT)
public final class AmbientSoundController {

    private static final float TARGET_VOLUME = 0.52F;
    private static final float FADE_STEP = 0.012F;

    @Nullable
    private static FadeableAmbientSound activeSound = null;
    @Nullable
    private static SoundEvent activeEvent = null;
    private static int activeTicks = 0;
    private static int retryCooldownTicks = 0;

    private AmbientSoundController() {
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null || mc.getSoundManager() == null) {
            stopAll(mc);
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        if (retryCooldownTicks > 0) {
            retryCooldownTicks--;
        }

        float scaledVolume = MathHelper.clamp(TARGET_VOLUME * (float) ModConfig.getAmbientVolume(), 0.0F, 1.0F);
        SoundEvent desired = (scaledVolume <= 0.005F) ? null : selectDesiredAmbient(mc.level, mc.player);

        if (desired == null) {
            if (activeSound != null) {
                activeSound.beginFadeOut();
                if (activeSound.isStopped() || !mc.getSoundManager().isActive(activeSound)) {
                    mc.getSoundManager().stop(activeSound);
                    activeSound = null;
                    activeEvent = null;
                    activeTicks = 0;
                }
            }
            return;
        }

        if (activeSound != null && !activeSound.isStopped() && desired == activeEvent) {
            activeTicks++;
            if (activeTicks > 12 && !mc.getSoundManager().isActive(activeSound)) {
                activeSound.forceStop();
                mc.getSoundManager().stop(activeSound);
                activeSound = null;
                activeEvent = null;
                activeTicks = 0;
                retryCooldownTicks = 20;
                return;
            }
            activeSound.setTargetVolume(scaledVolume);
            return;
        }

        if (activeSound != null && !activeSound.isStopped()) {
            activeSound.beginFadeOut();
            if (!activeSound.isDoneFading() && mc.getSoundManager().isActive(activeSound)) {
                return;
            }
            activeSound.forceStop();
            mc.getSoundManager().stop(activeSound);
            activeSound = null;
            activeEvent = null;
            activeTicks = 0;
        }

        if (retryCooldownTicks > 0) {
            return;
        }

        FadeableAmbientSound next = new FadeableAmbientSound(desired, scaledVolume);
        activeSound = next;
        activeEvent = desired;
        activeTicks = 0;
        retryCooldownTicks = 20;
        mc.getSoundManager().play(next);
    }

    public static void stopAll(@Nullable Minecraft mc) {
        if (activeSound != null) {
            activeSound.forceStop();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().stop(activeSound);
            }
            activeSound = null;
            activeEvent = null;
        }
        activeTicks = 0;
        retryCooldownTicks = 0;
    }

    @Nullable
    private static SoundEvent selectDesiredAmbient(ClientWorld world, ClientPlayerEntity player) {
        if (ClientHorrorState.curseCleared && !ClientHorrorState.inNightmareRealm && !ClientHorrorState.parkourActive) {
            return null;
        }
        if (ClientHorrorState.silenceWindowTicks > 0) {
            return null;
        }
        if (ClientHorrorState.nearbyBossPhase > 0) {
            return ModSounds.MUSIC_HORROR_GOD_BOSS.get();
        }
        if (ClientHorrorState.isInPursuitMusicState || ClientHorrorState.iSeeYouActive) {
            return ModSounds.MUSIC_PURSUIT.get();
        }
        if (ClientHorrorState.inNightmareRealm || ClientHorrorState.parkourActive) {
            return ModSounds.AMBIENT_NIGHTMARE_REALM.get();
        }
        long tod = world.getDayTime() % 24000L;
        boolean isNight = tod >= 12500L && tod <= 23500L;

        if (ClientHorrorState.shouldRenderEyeMoon() && (isNight || ClientHorrorState.nightmareActive)) {
            return ModSounds.AMBIENT_EYE_MOON.get();
        }
        if (ClientHorrorState.shouldRenderBloodMoon() && isNight) {
            return ModSounds.AMBIENT_BLOOD_MOON.get();
        }
        boolean deepCave = player.getY() < 42.0D && !world.canSeeSky(player.blockPosition());
        if (deepCave || ClientHorrorState.nearbyHorrorIn32Blocks) {
            return ModSounds.AMBIENT_DEEP_PARANOIA.get();
        }
        return null;
    }

    private static final class FadeableAmbientSound extends TickableSound {
        private float targetVolume;
        private boolean fadingOut = false;

        private FadeableAmbientSound(SoundEvent event, float targetVolume) {
            super(event, SoundCategory.AMBIENT);
            this.looping = true;
            this.delay = 0;
            this.volume = 0.01F;
            this.pitch = 1.0F;
            this.x = 0.0D;
            this.y = 0.0D;
            this.z = 0.0D;
            this.relative = true;
            this.attenuation = AttenuationType.NONE;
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
            return this.fadingOut && this.volume <= 0.02F;
        }

        private void forceStop() {
            this.stop();
        }

        @Override
        public void tick() {
            if (this.fadingOut) {
                this.volume = Math.max(0.0F, this.volume - FADE_STEP * 1.5F);
                if (this.volume <= 0.01F) {
                    this.stop();
                }
            } else {
                this.volume = Math.min(this.targetVolume, this.volume + FADE_STEP);
            }
        }
    }
}
