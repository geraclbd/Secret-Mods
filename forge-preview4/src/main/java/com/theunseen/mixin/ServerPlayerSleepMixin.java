package com.theunseen.mixin;

import com.mojang.datafixers.util.Either;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.ISeeYouTracker;
import com.theunseen.horror.sequence.BedsideNightmareSequence;
import com.theunseen.init.ModSounds;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerSleepMixin {

    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void theunseen$blockSleepDuringTerror(
            BlockPos bedPos,
            CallbackInfoReturnable<Either<PlayerEntity.SleepResult, Unit>> cir
    ) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        ServerWorld level = self.getLevel();
        if (level == null || level.isClientSide || !HorrorEventHandler.isValidHorrorTarget(self)) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }

        boolean chaseActive = ISeeYouTracker.isActiveFor(self.getUUID());
        boolean bedsideActive = BedsideNightmareSequence.isActiveFor(self.getUUID());
        boolean inNightmareRealm = NightmareRealmManager.isInNightmareRealm(self);
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        boolean nightmareActive = false;
        if (overworld != null) {
            HorrorWorldData data = HorrorWorldData.get(overworld);
            int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
            nightmareActive = !data.isCurseCleared() && !data.isParkourActive()
                    && effectiveDay >= ModConfig.getNightmareDayInterval();
        }

        if (!chaseActive && !bedsideActive && !inNightmareRealm && !nightmareActive) {
            return;
        }

        if (self.isSleeping()) {
            self.stopSleeping();
        }
        if (self.getPose() == Pose.SLEEPING) {
            self.setPose(Pose.STANDING);
        }

        String key = chaseActive
                ? "message.theunseen.cannot_sleep_chase"
                : "message.theunseen.cannot_sleep_nightmare";

        self.sendMessage(
                new TranslationTextComponent(key)
                        .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                Util.NIL_UUID
        );
        self.addEffect(new EffectInstance(Effects.BLINDNESS, 30, 0, false, true));
        HorrorEventHandler.playPrivateSound(
                self,
                ModSounds.WHISPER.get(),
                SoundCategory.HOSTILE,
                self.getX(),
                self.getY(),
                self.getZ(),
                1.6F,
                0.6F
        );
        cir.setReturnValue(Either.left(PlayerEntity.SleepResult.NOT_SAFE));
    }
    @Inject(method = "startSleepInBed", at = @At("RETURN"), cancellable = true)
    private void theunseen$afterSuccessfulSleep(BlockPos pos,
            CallbackInfoReturnable<Either<PlayerEntity.SleepResult, Unit>> result) {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        if (result.getReturnValue().right().isPresent() && player.isSleeping()
                && HorrorEventHandler.isValidHorrorTarget(player)
                && com.theunseen.dimension.FalseAwakeningManager.tryStartFromSleep(player, pos)) {
            result.setReturnValue(Either.left(PlayerEntity.SleepResult.OTHER_PROBLEM));
        }
    }
}
