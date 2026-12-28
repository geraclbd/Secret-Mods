package com.theunseen.horror;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.server.ServerWorld;

/**
 * Dynamic anomalous weather controller: Ash Drizzle (type=1) and Crimson Calm (type=2).
 * Lightweight — ticks particles only near players every 10 ticks, never modifies chunks.
 */
public final class AnomalousWeatherManager {

    public static final int WEATHER_NONE = 0;
    public static final int WEATHER_ASH = 1;
    public static final int WEATHER_CRIMSON_CALM = 2;

    private AnomalousWeatherManager() {
    }

    public static void trigger(ServerWorld overworld, int type, int durationTicks, boolean announce) {
        if (overworld == null || overworld.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        data.setAnomalousWeather(type, durationTicks);
        if (announce && type != WEATHER_NONE) {
            String key = (type == WEATHER_ASH)
                    ? "message.theunseen.weather_ash"
                    : "message.theunseen.weather_crimson_calm";
            for (ServerPlayerEntity p : overworld.players()) {
                p.sendMessage(new TranslationTextComponent(key)
                        .withStyle(TextFormatting.DARK_RED, TextFormatting.ITALIC), Util.NIL_UUID);
                p.getLevel().playSound(null, p.getX(), p.getY() + 8.0D, p.getZ(),
                        ModSounds.GOD_AMBIENT.get(), SoundCategory.WEATHER, 0.75F, 0.65F);
            }
        }
    }

    public static void tickServer(ServerWorld overworld) {
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        data.tickAnomalousWeather();
        int type = data.getAnomalousWeatherType();
        if (type == WEATHER_NONE || overworld.getGameTime() % 10 != 0) {
            return;
        }
        for (ServerPlayerEntity p : overworld.players()) {
            if (!p.isAlive() || p.isSpectator()) {
                continue;
            }
            if (!overworld.canSeeSky(p.blockPosition().above())) {
                continue;
            }
            if (type == WEATHER_ASH) {
                overworld.sendParticles(p, ParticleTypes.ASH, false,
                        p.getX(), p.getY() + 6.0D, p.getZ(),
                        16, 8.0D, 3.5D, 8.0D, 0.02D);
            } else if (type == WEATHER_CRIMSON_CALM) {
                overworld.sendParticles(p, ModParticles.BLOOD_MIST.get(), false,
                        p.getX(), p.getY() + 3.5D, p.getZ(),
                        8, 7.0D, 2.5D, 7.0D, 0.01D);
                overworld.sendParticles(p, ParticleTypes.CRIMSON_SPORE, false,
                        p.getX(), p.getY() + 5.5D, p.getZ(),
                        10, 8.0D, 3.0D, 8.0D, 0.01D);
            }
        }
    }
}
