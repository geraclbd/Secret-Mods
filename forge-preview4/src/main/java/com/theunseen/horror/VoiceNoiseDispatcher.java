package com.theunseen.horror;

import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.CrawlerEntity;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.entity.ai.AbstractAdvancedHorrorEntity;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

/**
 * Серверный маршрутизатор голосовых триггеров.
 * НЕ импортирует классы Simple Voice Chat и полностью безопасен без мода voicechat.
 */
public final class VoiceNoiseDispatcher {

    private VoiceNoiseDispatcher() {
    }

    public static void onPlayerVoiceDetected(ServerPlayerEntity player, double decibels, boolean isScream) {
        if (!Double.isFinite(decibels) || !HorrorEventHandler.isValidHorrorTarget(player)) {
            return;
        }
        ServerWorld world = player.getLevel();
        if (world == null || world.isClientSide
                || world.getDifficulty() == Difficulty.PEACEFUL
                || !ModGameRules.canUnseenSpawn(world)) {
            return;
        }
        if (!NightmareRealmManager.NIGHTMARE_REALM.equals(world.dimension())
                && !ModConfig.isDimensionAllowed(world.dimension().location())) {
            return;
        }
        if (HorrorWorldData.get(world).isParkourActive()) {
            return;
        }

        BlockPos pos = player.blockPosition();
        if (!isScream) {
            boolean tenseEnv = HorrorEventHandler.getEffectiveLightLevel(world, player) < 8
                    || !world.canSeeSky(pos)
                    || world.isNight();
            if (!tenseEnv) {
                return;
            }

            // Обычная речь в темноте/пещере: срывает Незримого в CREEP и привлекает Безумцев
            AxisAlignedBB unseenBox = new AxisAlignedBB(pos).inflate(36.0D);
            List<UnseenEntity> unseenList = world.getEntitiesOfClass(UnseenEntity.class, unseenBox, UnseenEntity::isAlive);
            for (UnseenEntity unseen : unseenList) {
                if (unseen.isStalkingMode()) {
                    unseen.setMode(UnseenEntity.MODE_CREEPING);
                    unseen.setTargetPlayer(player);
                    unseen.getNavigation().moveTo(player.getX(), player.getY(), player.getZ(), 1.15D);
                } else if (unseen.isCreepingMode()) {
                    unseen.setTargetPlayer(player);
                    unseen.getNavigation().moveTo(player.getX(), player.getY(), player.getZ(), 1.15D);
                }
            }
            FrenziedEntity.alertSoundNearby(world, pos, 18.0D, player);
            CrawlerEntity.alertSoundNearby(world, pos, 22.0D, player);
            alertAdvancedHorrors(world, pos, 24.0D, isScream ? 1.0F : 0.55F);
            return;
        }

        // Крик / громкий голос: мгновенно срывает ближайших монстров в агрессивную охоту
        FrenziedEntity.alertSoundNearby(world, pos, 36.0D, player);
        CrawlerEntity.alertSoundNearby(world, pos, 36.0D, player);
        alertAdvancedHorrors(world, pos, 40.0D, 1.0F);

        AxisAlignedBB chaseBox = new AxisAlignedBB(pos).inflate(40.0D);
        List<UnseenEntity> unseenList = world.getEntitiesOfClass(UnseenEntity.class, chaseBox, UnseenEntity::isAlive);
        for (UnseenEntity unseen : unseenList) {
            if (unseen.isStalkingMode() || unseen.isCreepingMode()) {
                unseen.setMode(UnseenEntity.MODE_AGGRESSIVE_DAY15);
                unseen.setTargetPlayer(player);
                unseen.setTarget(player);
                world.playSound(
                        null,
                        unseen.getX(), unseen.getY() + 1.6D, unseen.getZ(),
                        ModSounds.STATIC_HIT.get(),
                        SoundCategory.HOSTILE,
                        2.4F,
                        0.62F
                );
            }
        }
    }

    private static void alertAdvancedHorrors(ServerWorld world, BlockPos pos, double radius, float loudness) {
        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(radius);
        List<AbstractAdvancedHorrorEntity> list = world.getEntitiesOfClass(
                AbstractAdvancedHorrorEntity.class, box, AbstractAdvancedHorrorEntity::isAlive);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).onNoiseHeard(pos, loudness);
        }
    }
}
