package com.theunseen.client.vfx;

import net.minecraft.client.audio.AudioStreamManager;
import net.minecraft.client.audio.IAudioStream;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.Sound;
import net.minecraft.client.audio.SoundEventAccessor;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

/**
 * Безопасная обёртка ISound для масштабирования громкости скримеров (ModConfig.jumpscareVolume)
 * и отключения позиционного затухания для стерео UI-звуков (screamer, heartbeat, static_hit).
 */
@OnlyIn(Dist.CLIENT)
public class VolumeScaledSound implements ISound {

    private final ISound delegate;
    private final float volumeScale;
    private final float pitchScale;
    private final boolean nonPositional;

    public static ISound wrap(ISound delegate, float volumeScale, boolean nonPositional) {
        return wrap(delegate, volumeScale, 1.0F, nonPositional);
    }

    public static ISound wrap(ISound delegate, float volumeScale, float pitchScale, boolean nonPositional) {
        if (delegate instanceof ITickableSound) {
            return new Tickable((ITickableSound) delegate, volumeScale, pitchScale, nonPositional);
        }
        return new VolumeScaledSound(delegate, volumeScale, pitchScale, nonPositional);
    }

    public VolumeScaledSound(ISound delegate, float volumeScale) {
        this(delegate, volumeScale, 1.0F, false);
    }

    public VolumeScaledSound(ISound delegate, float volumeScale, boolean nonPositional) {
        this(delegate, volumeScale, 1.0F, nonPositional);
    }

    public VolumeScaledSound(ISound delegate, float volumeScale, float pitchScale, boolean nonPositional) {
        this.delegate = delegate;
        this.volumeScale = Math.max(0.0F, Math.min(2.0F, volumeScale));
        this.pitchScale = Math.max(0.25F, Math.min(2.0F, pitchScale));
        this.nonPositional = nonPositional;
    }

    @Override
    public ResourceLocation getLocation() {
        return this.delegate.getLocation();
    }

    @Nullable
    @Override
    public SoundEventAccessor resolve(SoundHandler handler) {
        return this.delegate.resolve(handler);
    }

    @Override
    public Sound getSound() {
        return this.delegate.getSound();
    }

    @Override
    public SoundCategory getSource() {
        return this.delegate.getSource();
    }

    @Override
    public boolean isLooping() {
        return this.delegate.isLooping();
    }

    @Override
    public boolean isRelative() {
        return this.nonPositional || this.delegate.isRelative();
    }

    @Override
    public int getDelay() {
        return this.delegate.getDelay();
    }

    @Override
    public float getVolume() {
        return this.delegate.getVolume() * this.volumeScale;
    }

    @Override
    public float getPitch() {
        return this.delegate.getPitch() * this.pitchScale;
    }

    @Override
    public double getX() {
        return this.nonPositional ? 0.0D : this.delegate.getX();
    }

    @Override
    public double getY() {
        return this.nonPositional ? 0.0D : this.delegate.getY();
    }

    @Override
    public double getZ() {
        return this.nonPositional ? 0.0D : this.delegate.getZ();
    }

    @Override
    public AttenuationType getAttenuation() {
        return this.nonPositional ? AttenuationType.NONE : this.delegate.getAttenuation();
    }

    @Override
    public boolean canStartSilent() {
        return this.delegate.canStartSilent();
    }

    @Override
    public boolean canPlaySound() {
        return this.delegate.canPlaySound();
    }

    @Override
    public CompletableFuture<IAudioStream> getStream(AudioStreamManager manager, Sound sound, boolean looping) {
        return this.delegate.getStream(manager, sound, looping);
    }

    /**
     * Tickable wrapper that prevents ITickableSound loops from leaking permanently
     * inside Minecraft's OpenAL sound channel pool when volume-scaled or damped.
     */
    @OnlyIn(Dist.CLIENT)
    public static final class Tickable extends VolumeScaledSound implements ITickableSound {
        private final ITickableSound tickableDelegate;

        public Tickable(ITickableSound delegate, float volumeScale, float pitchScale, boolean nonPositional) {
            super(delegate, volumeScale, pitchScale, nonPositional);
            this.tickableDelegate = delegate;
        }

        @Override
        public boolean isStopped() {
            return this.tickableDelegate.isStopped();
        }

        @Override
        public void tick() {
            this.tickableDelegate.tick();
        }
    }
}
