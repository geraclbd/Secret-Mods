package com.theunseen.horror;

import com.theunseen.command.UnseenCommand;
import com.theunseen.horror.sequence.BedsideNightmareSequence;
import com.theunseen.horror.sequence.CabinSiegeSequence;
import com.theunseen.horror.sequence.SubterraneanEchoSystem;
import com.theunseen.compat.voicechat.VoicechatCompat;
import com.theunseen.config.ModConfig;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModBiomeTags;
import com.theunseen.init.ModEffects;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModParticles;
import com.theunseen.init.ModSounds;
import com.theunseen.init.ModTags;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.FakeAdvancementPacket;
import com.theunseen.network.packet.ForcedLookPacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.RedstoneOreBlock;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.WanderingTraderEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.PhantomEntity;
import net.minecraft.entity.passive.horse.TraderLlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.AbstractFurnaceContainer;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.DispenserContainer;
import net.minecraft.inventory.container.HopperContainer;
import net.minecraft.inventory.container.ShulkerBoxContainer;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.play.server.SPlaySoundEffectPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HorrorEventHandler {

    public static final ResourceLocation ADV_FIRST_ENCOUNTER =
            new ResourceLocation(com.theunseen.TheUnseenMod.MOD_ID, "first_encounter");
    public static final ResourceLocation ADV_SURVIVE_DAY_15 =
            new ResourceLocation(com.theunseen.TheUnseenMod.MOD_ID, "survive_day_15");
    public static final ResourceLocation ADV_BLIND_THE_STALKER =
            new ResourceLocation(com.theunseen.TheUnseenMod.MOD_ID, "blind_the_stalker");
    public static final ResourceLocation ADV_TRAP_HORROR =
            new ResourceLocation(com.theunseen.TheUnseenMod.MOD_ID, "trap_horror");
    public static final ResourceLocation ADV_SALT_DEFENSE =
            new ResourceLocation(com.theunseen.TheUnseenMod.MOD_ID, "salt_defense");

    private static final String NOTE_EXPIRY_TAG = "TheUnseenNoteExpiry";
    private static final String PERSISTENT_DATA_KEY = "TheUnseenPlayerData";
    private static final double GAZE_MAX_RANGE = 56.0D;
    private static final int GAZE_TRIGGER_TICKS = 6; // 0.3 сек при 20 TPS
    private static final int FREEZE_DURATION_TICKS = 80; // 4 сек
    private static final int MAX_SCHEDULED_FOOTSTEPS = 256;
    private static final int MAX_FROZEN_MOBS = 128;
    private static final int MAX_SOUND_COOLDOWNS_PER_PLAYER = 64;

    private static final Set<Item> HANDHELD_LIGHT_ITEMS;

    static {
        Set<Item> lights = new HashSet<Item>();
        lights.add(Items.TORCH);
        lights.add(Items.SOUL_TORCH);
        lights.add(Items.REDSTONE_TORCH);
        lights.add(Items.LANTERN);
        lights.add(Items.SOUL_LANTERN);
        lights.add(Items.GLOWSTONE);
        lights.add(Items.SEA_LANTERN);
        lights.add(Items.JACK_O_LANTERN);
        lights.add(Items.SHROOMLIGHT);
        lights.add(Items.CAMPFIRE);
        lights.add(Items.SOUL_CAMPFIRE);
        lights.add(Items.MAGMA_BLOCK);
        lights.add(Items.LAVA_BUCKET);
        lights.add(Items.END_ROD);
        lights.add(Items.BEACON);
        lights.add(Items.CONDUIT);
        lights.add(Items.BLAZE_ROD);
        lights.add(Items.BLAZE_POWDER);
        lights.add(Items.GLOWSTONE_DUST);
        lights.add(Items.SPECTRAL_ARROW);
        HANDHELD_LIGHT_ITEMS = Collections.unmodifiableSet(lights);
    }

    public static final int RESPAWN_GRACE_TICKS = 1200; // 60 секунд иммунитета после возрождения

    private static final Map<UUID, PlayerRuntimeState> PLAYER_STATES = new ConcurrentHashMap<UUID, PlayerRuntimeState>();
    private static final List<ScheduledFootstep> SCHEDULED_FOOTSTEPS = new ArrayList<ScheduledFootstep>();
    private static final Map<UUID, FrozenMobState> FROZEN_MOBS = new ConcurrentHashMap<UUID, FrozenMobState>();
    private static final Map<UUID, Long> RESPAWN_GRACE_UNTIL_TICK = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, Map<ResourceLocation, Long>> PRIVATE_SOUND_COOLDOWNS = new ConcurrentHashMap<UUID, Map<ResourceLocation, Long>>();

    private static int lastBroadcastDay = -1;
    private static boolean wasPeaceful = false;

    private HorrorEventHandler() {
    }

    // ==================== СЛУЖЕБНЫЕ ХЕЛПЕРЫ ЗАЩИТЫ, СВЕТА И ПРОГРЕССИИ ====================

    public static boolean isHoldingLightSource(@Nullable PlayerEntity player) {
        if (player == null) {
            return false;
        }
        return isLightItemStack(player.getMainHandItem()) || isLightItemStack(player.getOffhandItem());
    }

    private static boolean isLightItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (ModItems.ABYSSAL_LANTERN.isPresent() && item == ModItems.ABYSSAL_LANTERN.get()) {
            return true;
        }
        if (ModItems.FLASHBANG_LANTERN.isPresent() && item == ModItems.FLASHBANG_LANTERN.get()) {
            return true;
        }
        if (HANDHELD_LIGHT_ITEMS.contains(item)) {
            return true;
        }
        if (item instanceof BlockItem) {
            return ((BlockItem) item).getBlock().defaultBlockState().getLightEmission() >= 7;
        }
        return false;
    }

    public static int getEffectiveLightLevel(ServerWorld world, PlayerEntity player) {
        int blockLight = world.getMaxLocalRawBrightness(player.blockPosition());
        return isHoldingLightSource(player) ? Math.max(blockLight, 12) : blockLight;
    }

    public static boolean isInWorldSpawnProtection(@Nullable ServerWorld world, @Nullable BlockPos pos) {
        if (world == null || pos == null || world.dimension() != World.OVERWORLD) {
            return false;
        }
        MinecraftServer server = world.getServer();
        if (server == null) {
            return false;
        }
        int radius = server.getSpawnProtectionRadius();
        if (radius <= 0) {
            return false;
        }
        BlockPos spawn = world.getSharedSpawnPos();
        return Math.max(Math.abs(pos.getX() - spawn.getX()), Math.abs(pos.getZ() - spawn.getZ())) <= radius;
    }

    public static void grantRespawnGrace(@Nullable ServerPlayerEntity player) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        long now = (overworld != null) ? overworld.getGameTime() : player.getLevel().getGameTime();
        RESPAWN_GRACE_UNTIL_TICK.put(player.getUUID(), now + RESPAWN_GRACE_TICKS);
    }

    public static boolean hasRespawnGrace(@Nullable PlayerEntity player) {
        if (player == null || player.level == null || player.level.isClientSide) {
            return false;
        }
        UUID id = player.getUUID();
        Long until = RESPAWN_GRACE_UNTIL_TICK.get(id);
        if (until == null) {
            return false;
        }
        MinecraftServer server = player.level.getServer();
        ServerWorld overworld = (server != null) ? server.getLevel(World.OVERWORLD) : null;
        long now = (overworld != null) ? overworld.getGameTime() : player.level.getGameTime();
        if (now >= until) {
            RESPAWN_GRACE_UNTIL_TICK.remove(id);
            return false;
        }
        return true;
    }

    public static boolean isValidHorrorTarget(@Nullable PlayerEntity player) {
        if (player == null || !EntityPredicates.NO_CREATIVE_OR_SPECTATOR.test(player) || !player.isAlive()) {
            return false;
        }
        if (player.level != null && player.level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (player instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            ServerWorld spWorld = sp.getLevel();
            if (spWorld != null) {
                boolean isNightmare = NightmareRealmManager.NIGHTMARE_REALM.equals(spWorld.dimension());
                if (!isNightmare && !ModConfig.isDimensionAllowed(spWorld.dimension().location())) {
                    return false;
                }
            }
            if (isInWorldSpawnProtection(spWorld, sp.blockPosition())) {
                return false;
            }
            if (hasRespawnGrace(sp) && !HorrorWorldData.get(spWorld).isParkourActive()) {
                return false;
            }
        }
        return true;
    }

    public static int countActiveHorrorsNear(ServerWorld world, BlockPos center, double radius) {
        if (world == null || center == null) {
            return 0;
        }
        AxisAlignedBB box = new AxisAlignedBB(center).inflate(radius);
        int unseen = world.getEntitiesOfClass(UnseenEntity.class, box, UnseenEntity::isAlive).size();
        int frenzied = world.getEntitiesOfClass(FrenziedEntity.class, box, FrenziedEntity::isAlive).size();
        return unseen + frenzied;
    }

    public static boolean canModifyWorldBlocks(@Nullable ServerWorld world, @Nullable Entity actor) {
        if (world == null || world.isClientSide) {
            return false;
        }
        if (!ModConfig.isWorldInteractionsAllowed() || !ModGameRules.canModifyWorld(world)) {
            return false;
        }
        if (HorrorWorldData.get(world).isParkourActive()) {
            return false;
        }
        return ForgeEventFactory.getMobGriefingEvent(world, actor);
    }

    public static boolean canModifyWorldBlocksAt(@Nullable ServerWorld world, @Nullable BlockPos pos, @Nullable Entity actor) {
        return canModifyWorldBlocks(world, actor) && pos != null && !isInWorldSpawnProtection(world, pos);
    }

    /**
     * Жёсткий фильтр разрушаемых блоков: запрещены бедрок/барьеры/рамки портала (destroySpeed < 0),
     * блоки из BlockTags.WITHER_IMMUNE и любые блоки с BlockEntity (сундуки, шалкеры, механизмы).
     */
    public static boolean isSafeBreakableBlock(@Nullable ServerWorld world, @Nullable BlockPos pos, @Nullable Entity actor) {
        if (world == null || pos == null || !canModifyWorldBlocksAt(world, pos, actor) || !world.isLoaded(pos)) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (state.isAir(world, pos)) {
            return false;
        }
        if (state.getDestroySpeed(world, pos) < 0.0F) {
            return false;
        }
        if (state.is(BlockTags.WITHER_IMMUNE)) {
            return false;
        }
        if (state.getBlock() instanceof com.theunseen.block.ReinforcedRunicDoorBlock) {
            return false;
        }
        return !state.hasTileEntity() && world.getBlockEntity(pos) == null;
    }

    public static int countAliveUnseenForPlayer(ServerWorld world, UUID playerId, double radius) {
        if (world == null || playerId == null) {
            return 0;
        }
        PlayerEntity player = world.getPlayerByUUID(playerId);
        AxisAlignedBB box = (player != null)
                ? player.getBoundingBox().inflate(radius)
                : new AxisAlignedBB(-radius, 0.0D, -radius, radius, 256.0D, radius);
        List<UnseenEntity> list = world.getEntitiesOfClass(
                UnseenEntity.class,
                box,
                e -> e.isAlive() && playerId.equals(e.getTargetPlayerId())
        );
        return list.size();
    }

    public static void despawnExcessUnseenForPlayer(ServerWorld world, UUID playerId, @Nullable UUID keepEntityId) {
        if (world == null || playerId == null) {
            return;
        }
        List<UnseenEntity> toRemove = new ArrayList<UnseenEntity>();
        for (Entity entity : world.getEntities(ModEntities.UNSEEN.get(), e -> e.isAlive()
                && e instanceof UnseenEntity
                && playerId.equals(((UnseenEntity) e).getTargetPlayerId())
                && (keepEntityId == null || !keepEntityId.equals(e.getUUID())))) {
            toRemove.add((UnseenEntity) entity);
        }
        for (UnseenEntity old : toRemove) {
            old.remove();
        }
    }

    public static int getEffectiveProgressionDay(ServerWorld overworld) {
        if (overworld == null) return 1;
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.isDay21Active() || data.isDay21Completed()) return 21;
        long progressionTicks = data.getEffectiveProgressionTicks();
        return ModConfig.getEffectiveDay(progressionTicks);
    }

    public static int getPlayerParanoiaLevel(UUID playerId) {
        PlayerRuntimeState state = PLAYER_STATES.get(playerId);
        return (state != null) ? state.paranoiaLevel : 0;
    }

    // ==================== РЕГИСТРАЦИЯ КОМАНД И СИНХРОНИЗАЦИЯ ====================

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        UnseenCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            VoicechatCompat.onPlayerLogout(player.getUUID()); // a new connection starts with no consent
            if (player.getLevel() == null || player.getLevel().getServer() == null) {
                return;
            }
            ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
            PlayerRuntimeState state = PlayerRuntimeState.loadFromPlayer(player);
            if (state.wasLoggedOutDuringChase) {
                state.wasLoggedOutDuringChase = false;
                state.pendingAntiRelogTicks = 15;
                state.saveToPlayer(player);
            }
            PLAYER_STATES.put(player.getUUID(), state);

            if (overworld != null) {
                HorrorWorldData data = HorrorWorldData.get(overworld);
                if (data.needsCampaignReview() && player.getLevel().getServer().getPlayerList().isOp(player.getGameProfile())) {
                    player.sendMessage(new TranslationTextComponent("message.theunseen.review", data.getLegacyTicks(),
                            getEffectiveProgressionDay(overworld)), net.minecraft.util.Util.NIL_UUID);
                }
                if (!data.isParkourActive() && data.hasArenaReturn(player.getUUID())
                        && NightmareRealmManager.isInNightmareRealm(player)
                        && !player.getPersistentData().getBoolean("TheUnseenFalseRoom")) {
                    ServerPlayerEntity moved = NightmareRealmManager.returnPlayerFromSavedPosition(
                            player.getLevel().getServer(), player, data.getReturnPosition(player.getUUID()));
                    if (moved != null && !NightmareRealmManager.isInNightmareRealm(moved)) {
                        data.removeReturnPosition(player.getUUID());
                        player = moved;
                    }
                }
                if (data.shouldRestoreArena() && data.getParkourStartPos() != null) {
                    if (!NightmareRealmManager.isInNightmareRealm(player) || player.getPersistentData().getBoolean("TheUnseenFalseRoom")) {
                        HorrorWorldData.SavedReturnPosition existing = data.getReturnPosition(player.getUUID());
                        if (existing == null || NightmareRealmManager.NIGHTMARE_REALM.equals(existing.dimension)) {
                            data.saveReturnPosition(
                                    player.getUUID(),
                                    player.getLevel().dimension(),
                                    player.getX(),
                                    player.getY(),
                                    player.getZ(),
                                    player.yRot,
                                    player.xRot
                            );
                        }
                        data.markArenaReturn(player.getUUID());
                        BlockPos spawn = data.getRespawnPosForPlayer(player.getUUID());
                        ServerWorld realm = player.getLevel().getServer().getLevel(NightmareRealmManager.NIGHTMARE_REALM);
                        if (spawn != null && realm != null) {
                            ServerPlayerEntity moved = NightmareRealmManager.safeTeleport(
                                    player, realm, spawn.getX() + 0.5D, spawn.getY() + 0.1D, spawn.getZ() + 0.5D, 0.0F, 0.0F
                            );
                            if (moved != null) {
                                player = moved;
                            }
                        }
                    }
                }
            }
            syncPlayer(player, true);
            // Auto-grant Horror Journal once on first login
            if (!player.getPersistentData().getBoolean("TheUnseenJournalGranted")) {
                player.getPersistentData().putBoolean("TheUnseenJournalGranted", true);
                net.minecraft.item.ItemStack journal = new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.HORROR_JOURNAL.get());
                if (!player.inventory.add(journal)) {
                    player.drop(journal, false);
                }
            }
            if (overworld != null) {
                RitualManager.syncJournal(player, HorrorWorldData.get(overworld), false);
            }
            if (!player.getPersistentData().getBoolean("TheUnseenSafetyWarned")) {
                player.getPersistentData().putBoolean("TheUnseenSafetyWarned", true);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.safety_warning")
                                .withStyle(TextFormatting.YELLOW),
                        Util.NIL_UUID
                );
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            if (player.getLevel() == null || player.getLevel().getServer() == null) {
                return;
            }
            HorrorWorldData data = HorrorWorldData.get(player.getLevel());
            if (data.shouldRestoreArena()) {
                BlockPos respawn = data.getRespawnPosForPlayer(player.getUUID());
                ServerWorld realm = player.getLevel().getServer().getLevel(NightmareRealmManager.NIGHTMARE_REALM);
                if (respawn != null && realm != null) {
                    ServerPlayerEntity moved = NightmareRealmManager.safeTeleport(
                            player, realm, respawn.getX() + 0.5D, respawn.getY() + 0.1D, respawn.getZ() + 0.5D, 0.0F, 0.0F
                    );
                    if (moved != null) {
                        player = moved;
                    }
                }
            }
            if (!event.isEndConquered()) {
                grantRespawnGrace(player);
            }
            syncPlayer(player, true);
            // Auto-grant Horror Journal once on first login
            if (!player.getPersistentData().getBoolean("TheUnseenJournalGranted")) {
                player.getPersistentData().putBoolean("TheUnseenJournalGranted", true);
                net.minecraft.item.ItemStack journal = new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.HORROR_JOURNAL.get());
                if (!player.inventory.add(journal)) {
                    player.drop(journal, false);
                }
            }
            RitualManager.syncJournal(player, data, false);
            if (!player.getPersistentData().getBoolean("TheUnseenSafetyWarned")) {
                player.getPersistentData().putBoolean("TheUnseenSafetyWarned", true);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.safety_warning")
                                .withStyle(TextFormatting.YELLOW),
                        Util.NIL_UUID
                );
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            MinecraftServer server = (player.getLevel() != null) ? player.getLevel().getServer() : null;
            cleanupPlayerTransientState(player, server);
            syncPlayer(player, true);
            // Auto-grant Horror Journal once on first login
            if (!player.getPersistentData().getBoolean("TheUnseenJournalGranted")) {
                player.getPersistentData().putBoolean("TheUnseenJournalGranted", true);
                net.minecraft.item.ItemStack journal = new net.minecraft.item.ItemStack(com.theunseen.init.ModItems.HORROR_JOURNAL.get());
                if (!player.inventory.add(journal)) {
                    player.drop(journal, false);
                }
            }
            ServerWorld overworld = (server != null) ? server.getLevel(World.OVERWORLD) : null;
            if (overworld != null) {
                RitualManager.syncJournal(player, HorrorWorldData.get(overworld), false);
            }
            if (!player.getPersistentData().getBoolean("TheUnseenSafetyWarned")) {
                player.getPersistentData().putBoolean("TheUnseenSafetyWarned", true);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.safety_warning")
                                .withStyle(TextFormatting.YELLOW),
                        Util.NIL_UUID
                );
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        MinecraftServer server = (player.getLevel() != null) ? player.getLevel().getServer() : null;
        cleanupPlayerTransientState(player, server);
    }

    private static void cleanupPlayerTransientState(ServerPlayerEntity player, @Nullable MinecraftServer server) {
        UUID id = player.getUUID();
        synchronized (SCHEDULED_FOOTSTEPS) {
            SCHEDULED_FOOTSTEPS.removeIf(step -> step.playerId.equals(id));
        }
        unfreezeAndClearMobs(server, id);
        ISeeYouTracker.stopForPlayer(id, server);
        BedsideNightmareSequence.clearPlayer(id, server);
        CabinSiegeSequence.clearPlayer(id, server);
        SubterraneanEchoSystem.clearPlayer(id);
        EnvironmentAnalyzer.clearPlayer(id);
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (!(event.getWorld() instanceof ServerWorld) || FROZEN_MOBS.isEmpty()) {
            return;
        }
        ServerWorld sw = (ServerWorld) event.getWorld();
        RegistryKey<World> dim = sw.dimension();
        int chunkX = event.getChunk().getPos().x;
        int chunkZ = event.getChunk().getPos().z;
        Iterator<Map.Entry<UUID, FrozenMobState>> it = FROZEN_MOBS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, FrozenMobState> entry = it.next();
            FrozenMobState st = entry.getValue();
            if (!st.dimension.equals(dim)) {
                continue;
            }
            Entity entity = sw.getEntity(entry.getKey());
            if (entity == null || !entity.isAlive()) {
                it.remove();
                continue;
            }
            if ((entity.blockPosition().getX() >> 4) == chunkX
                    && (entity.blockPosition().getZ() >> 4) == chunkZ) {
                if (entity instanceof MobEntity) {
                    MobEntity mob = (MobEntity) entity;
                    mob.setNoAi(false);
                    mob.getNavigation().stop();
                }
                it.remove();
            }
        }
    }

    private static void unfreezeAndClearMobs(@Nullable MinecraftServer server, @Nullable UUID onlyTargetPlayerId) {
        Iterator<Map.Entry<UUID, FrozenMobState>> it = FROZEN_MOBS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, FrozenMobState> entry = it.next();
            FrozenMobState st = entry.getValue();
            if (onlyTargetPlayerId != null && !onlyTargetPlayerId.equals(st.targetPlayerId)) {
                continue;
            }
            if (server != null) {
                ServerWorld world = server.getLevel(st.dimension);
                if (world != null) {
                    Entity entity = world.getEntity(entry.getKey());
                    if (entity instanceof MobEntity && entity.isAlive()) {
                        ((MobEntity) entity).setNoAi(false);
                    }
                }
            }
            it.remove();
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal() == null || event.getPlayer() == null) {
            return;
        }
        CompoundNBT origRoot = event.getOriginal().getPersistentData();
        if (origRoot.getBoolean("TheUnseenSafetyWarned")) {
            event.getPlayer().getPersistentData().putBoolean("TheUnseenSafetyWarned", true);
        }
        if (origRoot.contains(PERSISTENT_DATA_KEY)) {
            CompoundNBT copy = origRoot.getCompound(PERSISTENT_DATA_KEY).copy();
            if (event.isWasDeath()) {
                copy.putBoolean("WasLoggedOutDuringChase", false);
                copy.putBoolean("WasLoggedOutChaseAttack", false);
            }
            event.getPlayer().getPersistentData().put(PERSISTENT_DATA_KEY, copy);
        }
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity cloned = (ServerPlayerEntity) event.getPlayer();
            if (event.getOriginal() instanceof ServerPlayerEntity) {
                HorrorPacingEngine.copyPersistentData((ServerPlayerEntity) event.getOriginal(), cloned);
                SanityManager.copyPersistentData((ServerPlayerEntity) event.getOriginal(), cloned);
                com.theunseen.entity.ai.PlayerEncounterMemory.copyOnClone((ServerPlayerEntity) event.getOriginal(), cloned);
            }
            PLAYER_STATES.put(cloned.getUUID(), PlayerRuntimeState.loadFromPlayer(cloned));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() != null) {
            UUID id = event.getPlayer().getUUID();
            PlayerRuntimeState state = PLAYER_STATES.remove(id);
            if (event.getPlayer() instanceof ServerPlayerEntity) {
                ServerPlayerEntity sp = (ServerPlayerEntity) event.getPlayer();
                if (state == null) {
                    state = PlayerRuntimeState.loadFromPlayer(sp);
                }
                boolean activeISeeYou = ISeeYouTracker.isActiveFor(id);
                boolean inActiveNightmare = false;
                boolean nearbyPursuer = false;

                ServerWorld world = sp.getLevel();
                if (world != null && world.getServer() != null) {
                    ServerWorld overworld = world.getServer().getLevel(World.OVERWORLD);
                    if (overworld != null) {
                        HorrorWorldData data = HorrorWorldData.get(overworld);
                        int effectiveDay = getEffectiveProgressionDay(overworld);
                        int nightmareStart = ModConfig.getNightmareDayInterval();
                        inActiveNightmare = !data.isCurseCleared() && !data.isParkourActive()
                                && effectiveDay >= nightmareStart
                                && effectiveDay < ModConfig.getFinalParkourDay();
                    }
                    if (NightmareRealmManager.isInNightmareRealm(sp)
                            && (overworld == null || !HorrorWorldData.get(overworld).isParkourActive())) {
                        NightmareRealmManager.cleanupLaneForLogout(world.getServer(), id);
                    }
                    List<UnseenEntity> unseenPursuers = world.getEntitiesOfClass(
                            UnseenEntity.class,
                            sp.getBoundingBox().inflate(40.0D),
                            e -> e.isAlive() && (e.isAggressiveMode() || e.isCreepingMode())
                    );
                    List<FrenziedEntity> frenziedPursuers = world.getEntitiesOfClass(
                            FrenziedEntity.class,
                            sp.getBoundingBox().inflate(40.0D),
                            e -> e.isAlive() && (e.isFrenzied() || e.isAlerting())
                    );
                    nearbyPursuer = !unseenPursuers.isEmpty() || !frenziedPursuers.isEmpty();
                }

                if (isValidHorrorTarget(sp) && (activeISeeYou || state.pendingAntiRelogTicks > 0 || nearbyPursuer || inActiveNightmare)) {
                    state.wasLoggedOutDuringChase = true;
                    state.wasLoggedOutChaseAttack = activeISeeYou || state.wasLoggedOutChaseAttack;
                }
                state.saveToPlayer(sp);
            }
            RESPAWN_GRACE_UNTIL_TICK.remove(id);
            PRIVATE_SOUND_COOLDOWNS.remove(id);
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            synchronized (SCHEDULED_FOOTSTEPS) {
                SCHEDULED_FOOTSTEPS.removeIf(step -> step.playerId.equals(id));
            }
            unfreezeAndClearMobs(server, id);
            ISeeYouTracker.stopForPlayer(id, server);
            ISeeYouTracker.removePlayerCooldown(id);
            BedsideNightmareSequence.clearPlayer(id, server);
            CabinSiegeSequence.clearPlayer(id, server);
            SubterraneanEchoSystem.clearPlayer(id);
            EnvironmentAnalyzer.clearPlayer(id);
            if (event.getPlayer() instanceof ServerPlayerEntity) {
                HorrorPacingEngine.saveAndClearPlayer((ServerPlayerEntity) event.getPlayer());
                com.theunseen.dimension.FalseAwakeningManager.clearPlayer(id);
                SanityManager.saveAndClearPlayer((ServerPlayerEntity) event.getPlayer());
            } else {
                HorrorPacingEngine.clearPlayer(id);
                SanityManager.clearPlayer(id);
            }
            NightmareRealmManager.clearPlayerRuntime(id);
            com.theunseen.nightfall.weapon.NightfallWeaponServerHandler.clearPlayer(id);
            ModNetworking.clearSyncCacheForPlayer(id);
            VoicechatCompat.onPlayerLogout(id);
        }
    }

    public static void clearTransientOnReset(@Nullable MinecraftServer server) {
        com.theunseen.dimension.FalseAwakeningManager.clearAll();
        synchronized (SCHEDULED_FOOTSTEPS) {
            SCHEDULED_FOOTSTEPS.clear();
        }
        unfreezeAndClearMobs(server, null);
        PRIVATE_SOUND_COOLDOWNS.clear();
    }

    private static void clearAllRuntimeCaches(@Nullable MinecraftServer server) {
        PLAYER_STATES.clear();
        RESPAWN_GRACE_UNTIL_TICK.clear();
        PRIVATE_SOUND_COOLDOWNS.clear();
        synchronized (SCHEDULED_FOOTSTEPS) {
            SCHEDULED_FOOTSTEPS.clear();
        }
        unfreezeAndClearMobs(server, null);
        ISeeYouTracker.clearAll(server);
        BedsideNightmareSequence.clearAll(server);
        CabinSiegeSequence.clearAll(server);
        SubterraneanEchoSystem.clearAll();
        EnvironmentAnalyzer.clearAll();
        HorrorPacingEngine.clearAll();
        SanityManager.clearAll();
        StructureEventDirector.clearPendingMarkers();
        NightmareRealmManager.clearAllRuntimeCaches();
        ModNetworking.clearAllSyncCaches();
        com.theunseen.nightfall.weapon.NightfallWeaponServerHandler.clearAll();
        Day15NightmareHandler.resetTimers();
        HorrorParkourManager.resetRuntimeTimers();
        VoicechatCompat.shutdownIfLoaded();
        lastBroadcastDay = -1;
        wasPeaceful = false;
    }

    @SubscribeEvent
    public static void onServerStopping(FMLServerStoppingEvent event) {
        clearAllRuntimeCaches(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(FMLServerStoppedEvent event) {
        clearAllRuntimeCaches(null);
        com.theunseen.entity.ai.PlayerEncounterMemory.clearAll();
        com.theunseen.dimension.FalseAwakeningManager.clearAll();
        ParanormalEventDirector.clearAll();
    }

    public static void syncPlayer(ServerPlayerEntity player) {
        syncPlayer(player, false);
    }

    public static void syncPlayer(ServerPlayerEntity player, boolean force) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        MinecraftServer server = player.getLevel().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        int effectiveDay = (overworld != null) ? getEffectiveProgressionDay(overworld) : 1;
        HorrorWorldData data = HorrorWorldData.get(player.getLevel());

        boolean peaceful = (overworld != null && overworld.getDifficulty() == Difficulty.PEACEFUL)
                || player.getLevel().getDifficulty() == Difficulty.PEACEFUL;
        boolean curseCleared = data.isCurseCleared();
        boolean parkour = data.isParkourActive();
        int nightmareStart = ModConfig.getNightmareDayInterval();
        boolean nightmare = !peaceful && !curseCleared && !parkour
                && effectiveDay >= nightmareStart && effectiveDay < ModConfig.getFinalParkourDay()
                && (!data.isPendingNightmare() || data.isDay15Announced());
        boolean iSeeYou = !peaceful && ISeeYouTracker.isActiveFor(player.getUUID());
        boolean muteMusic = !peaceful && (iSeeYou || nightmare || parkour);
        int titleMode = (!peaceful && (nightmare || parkour)) ? Math.max(1, Day15NightmareHandler.getCurrentWindowTitleMode()) : 0;

        ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                effectiveDay,
                iSeeYou,
                ISeeYouTracker.getCurrentDistance(player.getUUID()),
                ISeeYouTracker.isBehindYouPhase(player.getUUID()),
                nightmare,
                parkour,
                0,
                0,
                titleMode,
                muteMusic,
                curseCleared,
                ""
        ), force);
    }

    public static void syncAllPlayers(@Nullable MinecraftServer server) {
        if (server == null) {
            return;
        }
        List<ServerPlayerEntity> snapshot = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : snapshot) {
            syncPlayer(player);
        }
    }

    // ==================== СЕРВЕРНЫЙ И ИГРОЦКИЙ ТИКИ ====================

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        RayTraceResult ray = event.getRayTraceResult();
        if (ray == null || ray.getType() != RayTraceResult.Type.ENTITY) {
            return;
        }
        Entity hit = ((EntityRayTraceResult) ray).getEntity();
        if (hit instanceof UnseenEntity) {
            UnseenEntity unseen = (UnseenEntity) hit;
            if (unseen.isStalkingMode()) {
                // Стрелы и снаряды проходят насквозь наблюдающую тень, растворяя её в дыму
                event.setCanceled(true);
                if (!unseen.level.isClientSide) {
                    unseen.vanishWithSmoke(true);
                }
            }
        }
    }

    public static boolean isSilentlyExtinguishableLitBlock(@Nullable BlockState state) {
        if (state == null || !state.hasProperty(BlockStateProperties.LIT)
                || !Boolean.TRUE.equals(state.getValue(BlockStateProperties.LIT))) {
            return false;
        }
        if (state.getBlock() instanceof AbstractFurnaceBlock || state.getBlock() instanceof RedstoneOreBlock) {
            return false;
        }
        if (state.getBlock() instanceof CampfireBlock || state.is(ModTags.STALKER_BREAKABLE_LIGHTS)) {
            return true;
        }
        ResourceLocation id = state.getBlock().getRegistryName();
        return id != null && id.getPath().contains("candle");
    }

    public static boolean trySilentlySnuffLitBlock(ServerWorld world, BlockPos pos, @Nullable Entity actor) {
        if (world == null || pos == null || !world.isLoaded(pos) || !canModifyWorldBlocksAt(world, pos, actor)) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (!isSilentlyExtinguishableLitBlock(state)) {
            return false;
        }
        world.setBlock(pos, state.setValue(BlockStateProperties.LIT, Boolean.FALSE), 3);
        world.sendParticles(
                ModParticles.SHADOW_SMOKE.get(),
                pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                4, 0.18D, 0.16D, 0.18D, 0.015D
        );
        world.sendParticles(
                ParticleTypes.SMOKE,
                pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                2, 0.12D, 0.12D, 0.12D, 0.01D
        );
        return true;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }

        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (overworld.getGameTime() % 20L == 0L) VoicechatCompat.disableIfNeeded();
        boolean campaignRunning = ModGameRules.isCountdownEnabled(overworld)
                && overworld.getDifficulty() != Difficulty.PEACEFUL
                && !server.getPlayerList().getPlayers().isEmpty()
                && !data.isCurseCleared() && !data.isParkourActive() && !data.isDay21Active();
        data.advanceProgressionTime(overworld.getGameTime(), campaignRunning);
        if (overworld.getDifficulty() == Difficulty.PEACEFUL) {
            if (ISeeYouTracker.hasAnyActive()) {
                ISeeYouTracker.clearAll(server);
            }
            if (!FROZEN_MOBS.isEmpty()) {
                unfreezeAndClearMobs(server, null);
            }
            synchronized (SCHEDULED_FOOTSTEPS) {
                if (!SCHEDULED_FOOTSTEPS.isEmpty()) {
                    SCHEDULED_FOOTSTEPS.clear();
                }
            }
            if (!wasPeaceful) {
                wasPeaceful = true;
                syncAllPlayers(server);
            }
            if (overworld.getGameTime() % 20L == 0L) {
                for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
                    SanityManager.tickPlayer20(p, p.getLevel(), 0);
                    if (p.getPersistentData().getInt("NF120Fear") != 0 || overworld.getGameTime()%100L == 0) {
                        p.getPersistentData().putInt("NF120Fear", 0);
                        ModNetworking.sendToPlayer(p, new com.theunseen.network.FieldPacket(0,
                            data.isDay21Active() || data.isDay21Completed() ? 4 : RememberDirector.chapter(getEffectiveProgressionDay(overworld)), 0));
                    }
                }
            }
            return;
        }
        if (wasPeaceful) {
            wasPeaceful = false;
            syncAllPlayers(server);
        }
        int effectiveDay = getEffectiveProgressionDay(overworld);

        if (effectiveDay != lastBroadcastDay) {
            lastBroadcastDay = effectiveDay;
            syncAllPlayers(server);
        }

        // Тики общих подсистем
        tickScheduledFootsteps(server);
        tickFrozenMobs(server);
        ISeeYouTracker.tick(server);
        BedsideNightmareSequence.tick(server);
        CabinSiegeSequence.tick(server);
        SubterraneanEchoSystem.tick(server);
        AnomalousWeatherManager.tickServer(overworld);

        // A legacy or interrupted finalization can contain both flags. Restore return positions
        // before any secret-day tick, and never award a second parkour victory.
        if (data.isParkourActive() && (data.isFinalParkourCompleted() || data.isCurseCleared()
                || data.isDay21Active() || data.isDay21Completed())) {
            HorrorParkourManager.exitParkourAndCleanup(server);
            if (!data.isCurseCleared() && !data.isDay21Active() && !data.isDay21Completed()) RitualManager.triggerEnding(server, "banishment");
        }

        // Per-player Sanity (every 20 ticks), Structure Discovery (every 60 ticks), Habits & Day 21
        Day21EndlessDirector.tick(server, overworld, data);
        long gt = overworld.getGameTime();
        if (gt % 60L == 0L) StructureEventDirector.drainPendingMarkers(overworld);
        if (gt % 20 == 0) {
            for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
                SanityManager.tickPlayer20(p, p.getLevel(), effectiveDay);
                RememberDirector.tick(p, data, effectiveDay, gt);
                com.theunseen.entity.ai.PlayerEncounterMemory.recordHabitTick(
                        p, p.isSprinting(), !p.getLevel().canSeeSky(p.blockPosition()) && p.getY() < 56.0D,
                        !p.getLevel().canSeeSky(p.blockPosition()) && p.getY() >= 56.0D
                );
                com.theunseen.entity.ai.PlayerEncounterMemory.recordAction(
                        p, p.blockPosition(),
                        p.isCrouching() ? com.theunseen.entity.ai.PlayerEncounterMemory.ActionType.SNEAK : com.theunseen.entity.ai.PlayerEncounterMemory.ActionType.WALK
                );
                if (gt % 60 == 0) {
                    StructureEventDirector.tickPlayer60(p, p.getLevel());
                    RitualManager.syncJournalIfChanged(p, data);
                }
                if (gt % 200 == 0 && !data.isCurseCleared() && !data.isDay21Active() && !data.isParkourActive()) {
                    if (!EntitySynergyDirector.tryTriggerSynergy(p, p.getLevel(), data, effectiveDay)) {
                        ParanormalEventDirector.tryFireRandom(p, p.getLevel(), effectiveDay);
                    }
                }
            }
        }

        if (data.needsCampaignReview() || data.isCurseCleared() || data.isDay21Active() || data.isDay21Completed()) {
            return;
        }

        if (!data.isParkourActive() && !ModGameRules.isCountdownEnabled(overworld)) return;

        // Уникальные события и предзнаменования для каждого дня 1..20
        TwentyDayChronicleDirector.tick(server, overworld, data, effectiveDay);

        // Автозапуск паркура на 20-й день (с учётом GameRule)
        if (ModGameRules.isCountdownEnabled(overworld) && ModGameRules.canUnseenSpawn(overworld)
                && effectiveDay >= ModConfig.getFinalParkourDay() && data.canStartFinalParkour()
                && server.getLevel(NightmareRealmManager.NIGHTMARE_REALM) != null) {
            for (ServerPlayerEntity online : new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers())) {
                if (online.isAlive() && !online.isSpectator() && !online.isCreative()) {
                    HorrorParkourManager.startParkour(server, online);
                    break;
                }
            }
            return;
        }

        if (data.isParkourActive()) {
            HorrorParkourManager.tickParkour(server, overworld, data);
        } else if (ModGameRules.isCountdownEnabled(overworld)
                && ModGameRules.canUnseenSpawn(overworld)
                && (effectiveDay >= ModConfig.getNightmareDayInterval() || data.isPendingNightmare())) {
            Day15NightmareHandler.tick(server, overworld, data, effectiveDay);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null
                || event.player.level == null || event.player.level.isClientSide) {
            return;
        }
        if (!(event.player instanceof ServerPlayerEntity)) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (!player.isAlive() || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        if (player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        PlayerRuntimeState state = PLAYER_STATES.computeIfAbsent(
                player.getUUID(),
                id -> PlayerRuntimeState.loadFromPlayer(player)
        );
        state.tickCooldowns();

        // Автоудаление проклятых записок из инвентаря через 10 секунд
        if (player.tickCount % 10 == 0) {
            cleanupExpiredNotes(player);
        }

        // Живой мир: рычание прирученных волков на сталкера, морозный пар/иней от Unseen и мигание проклятого Jukebox
        if (player.tickCount % 12 == 0) {
            tickLivingWorldFrostAndWolves(player);
        }
        if (player.tickCount % 25 == 0) {
            tickCursedJukeboxAtmosphere(player);
        }

        // Raycast-проверка прямого взгляда на любого сталкера UnseenEntity (> 0.3 сек = 6 тиков)
        checkPlayerGaze(player, state);

        // Обновляем счётчик неподвижности игрока
        updateStillCounter(player, state);

        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int effectiveDay = getEffectiveProgressionDay(overworld);
        if (effectiveDay >= 16 || data.isCurseCleared()) {
            grantAdvancement(player, ADV_SURVIVE_DAY_15);
        }
        if (data.isCurseCleared() || data.isParkourActive()) {
            return;
        }

        // Анти-релог: восстанавливаем погоню после перезахода с небольшой задержкой на прогрузку клиента
        if (state.pendingAntiRelogTicks > 0) {
            state.pendingAntiRelogTicks--;
            if (state.pendingAntiRelogTicks == 0) {
                boolean attackMode = state.wasLoggedOutChaseAttack;
                state.wasLoggedOutChaseAttack = false;
                if (ModGameRules.canUnseenSpawn(overworld) && isValidHorrorTarget(player)) {
                    player.addEffect(new EffectInstance(Effects.BLINDNESS, 50, 0, false, true));
                    player.addEffect(new EffectInstance(ModEffects.DREAD_PARALYSIS.get(), 50, 0, false, true));
                    playPrivateSound(
                            player, ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE,
                            player.getX(), player.getY(), player.getZ(), 2.5F, 0.50F
                    );
                    player.sendMessage(
                            new TranslationTextComponent("message.theunseen.anti_relog")
                                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                    ISeeYouTracker.start(
                            player,
                            attackMode ? ISeeYouTracker.FinaleMode.ATTACK : ISeeYouTracker.FinaleMode.RANDOM,
                            true
                    );
                }
                state.saveToPlayer(player);
            }
        }

        // Контекстный анализ окружения и подземное эхо (Y < 35)
        EnvironmentAnalyzer.ContextSnapshot ctx = EnvironmentAnalyzer.analyze(player);
        SubterraneanEchoSystem.onPlayerTick(player, ctx);
        if (player.tickCount % 20 == 0) {
            HorrorPacingEngine.tickTension(player, ctx, effectiveDay);
        }

        // Периодическое обновление и сохранение уровня паранойи в NBT игрока
        if (player.tickCount % 100 == 0) {
            ServerWorld pWorld = player.getLevel();
            int effLight = getEffectiveLightLevel(pWorld, player);
            boolean tense = effLight < 7 || pWorld.isNight() || (player.getY() < 48.0D && !pWorld.canSeeSky(player.blockPosition()));
            if (tense && isValidHorrorTarget(player)) {
                state.paranoiaLevel = Math.min(100, state.paranoiaLevel + (effectiveDay >= 10 ? 2 : 1));
            } else {
                state.paranoiaLevel = Math.max(0, state.paranoiaLevel - 1);
            }
            state.saveToPlayer(player);
        }

        if (!isValidHorrorTarget(player) || !ModGameRules.canUnseenSpawn(overworld)) {
            return;
        }

        // Ежедневные Безумцы: в обычном режиме с 5-го дня (или сразу при fastMode)
        if (ModConfig.isDailyFrenziedEnabled() && (effectiveDay >= 5 || ModConfig.isFastMode())) {
            tickDailyFrenziedSpawns(player, state, effectiveDay);
        }

        // Режиссура эскалации Дней 1–14: Тени (1–4) -> Присутствие (5–9) -> Осада (10–14)
        if (effectiveDay <= 14) {
            tickDays1To14(player, overworld, data, state, effectiveDay, ctx);
        }
    }

    private static void tickDailyFrenziedSpawns(ServerPlayerEntity player, PlayerRuntimeState state, int effectiveDay) {
        ServerWorld world = player.getLevel();
        Random random = player.getRandom();

        // Определяем лимит одновременно живых безумцев рядом и базовый интервал спавна
        int maxNearby = (effectiveDay >= 15) ? 3 : ((effectiveDay >= 10) ? 2 : 1);
        boolean guaranteedNewDaySpawn = (state.lastFrenziedSpawnDay < effectiveDay) && (state.frenziedDailyDelay <= 0);

        int globalCap = ModConfig.getMaxHorrorsPerPlayer();
        if (guaranteedNewDaySpawn || state.frenziedSpawnCooldown <= 0) {
            int totalNearby = countActiveHorrorsNear(world, player.blockPosition(), 64.0D);
            List<FrenziedEntity> existing = world.getEntitiesOfClass(
                    FrenziedEntity.class,
                    player.getBoundingBox().inflate(64.0D),
                    FrenziedEntity::isAlive
            );
            if (existing.size() < maxNearby && totalNearby < globalCap) {
                FrenziedEntity spawned = spawnFrenziedNear(player, false);
                if (spawned != null) {
                    state.lastFrenziedSpawnDay = effectiveDay;
                    int baseSeconds = (effectiveDay >= 15) ? 95 : ((effectiveDay >= 10) ? 135 : 185);
                    if (world.isNight() || getEffectiveLightLevel(world, player) < 7) {
                        baseSeconds = (int) (baseSeconds * 0.72D);
                    }
                    state.frenziedSpawnCooldown = ModConfig.scaleCooldownTicks(20 * (baseSeconds + random.nextInt(70)));
                    return;
                }
            }
            // Если не удалось найти точку или лимит уже достигнут — пробуем снова через 25 секунд
            state.frenziedSpawnCooldown = 20 * 25;
        }
    }

    @Nullable
    public static FrenziedEntity spawnFrenziedNear(ServerPlayerEntity player, boolean forceClose) {
        ServerWorld world = player.getLevel();
        Random random = player.getRandom();
        Vector3d forward = getHorizontalForward(player);
        double baseAngle = Math.atan2(forward.z, forward.x);

        double minDist = forceClose ? 16.0D : 24.0D;
        double distSpan = forceClose ? 7.0D : 15.0D;

        for (int attempt = 0; attempt < 36; attempt++) {
            double dist = minDist + random.nextDouble() * distSpan;
            double angle = forceClose
                    ? (baseAngle + (random.nextDouble() - 0.5D) * Math.toRadians(110.0D))
                    : (random.nextDouble() * Math.PI * 2.0D);

            int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
            int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
            BlockPos pos = findSafeGroundPos(world, sx, MathHelper.floor(player.getY()), sz, 10);
            if (pos == null) {
                continue;
            }
            if (!forceClose && !ModBiomeTags.canSpawnHorrors(world, pos)) {
                continue;
            }
            if (!forceClose && !isOutsidePlayerFov(player, pos) && attempt < 22) {
                continue;
            }

            FrenziedEntity frenzied = ModEntities.FRENZIED.get().create(world);
            if (frenzied == null) {
                return null;
            }
            float yaw = random.nextFloat() * 360.0F;
            frenzied.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            frenzied.yHeadRot = yaw;
            frenzied.yBodyRot = yaw;
            if (world.addFreshEntity(frenzied)) {
                // Тихий жуткий хрип вдалеке даёт игроку понять, что рядом кто-то появился
                world.playSound(
                        null, pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D,
                        ModSounds.FRENZIED_IDLE.get(), SoundCategory.HOSTILE, 1.3F, 0.85F
                );
                return frenzied;
            }
        }
        return null;
    }

    private static void tickDays1To14(ServerPlayerEntity player, ServerWorld overworld,
                                      HorrorWorldData data, PlayerRuntimeState state, int effectiveDay,
                                      EnvironmentAnalyzer.ContextSnapshot ctx) {
        Random random = player.getRandom();
        ServerWorld world = player.getLevel();

        // ===== СТАДИЯ 1: ДНИ 1–4 («ТЕНИ») =====
        // Только далёкое пассивное наблюдение UnseenEntity (35–50 бл.) без атак и редкие звуки глубоко в пещерах (Y < 20)
        if (effectiveDay <= 4) {
            if (state.stalkerCooldown <= 0) {
                UnseenEntity stalker = spawnStalker(player, false, 35.0D, 50.0D, true);
                state.stalkerCooldown = ModConfig.scaleCooldownTicks(stalker != null
                        ? (20 * (170 + random.nextInt(110)))
                        : (20 * 40));
            }
            if (player.getY() < 20.0D && !world.canSeeSky(player.blockPosition()) && state.footstepCooldown <= 0) {
                if (random.nextBoolean()) {
                    triggerFootstepsBehind(player);
                } else {
                    playPrivateSound(
                            player, ModSounds.WHISPER.get(), SoundCategory.AMBIENT,
                            player.getX() + (random.nextDouble() - 0.5D) * 6.0D,
                            player.getY() + 0.5D,
                            player.getZ() + (random.nextDouble() - 0.5D) * 6.0D,
                            0.65F, 0.52F + random.nextFloat() * 0.14F
                    );
                }
                state.footstepCooldown = ModConfig.scaleCooldownTicks(20 * (110 + random.nextInt(90)));
            }
            return;
        }

        boolean siegeStage = effectiveDay >= 10; // Дни 10–14 («Осада»), Дни 5–9 («Присутствие»)

        // 1. Шаги прямо за спиной, когда игрок стоит неподвижно
        if (state.stillTicks >= 40 && state.footstepCooldown <= 0
                && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.FOOTSTEPS_BEHIND)) {
            triggerFootstepsBehind(player);
            HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.FOOTSTEPS_BEHIND, 7.0F, 20 * 12);
            state.footstepCooldown = ModConfig.scaleCooldownTicks(
                    20 * ((siegeStage ? 90 : 130) + random.nextInt(siegeStage ? 90 : 110))
            );
        }

        // 2. Аномалии мира в радиусе 12 блоков вне взгляда (факелы и двери)
        if (state.worldAnomalyCooldown <= 0
                && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.WORLD_ANOMALY)) {
            boolean done = triggerWorldAnomalyOutOfSight(player);
            if (done) {
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.WORLD_ANOMALY, 8.0F, 20 * 14);
            }
            state.worldAnomalyCooldown = ModConfig.scaleCooldownTicks(done
                    ? (20 * ((siegeStage ? 80 : 115) + random.nextInt(85)))
                    : (20 * 28));
        }

        // 3. Событие "Замирание" мирных мобов (радиус 20 блоков на 4 сек — особенно активно в «Осаде»)
        if (state.freezeCooldown <= 0 && (siegeStage || random.nextFloat() < 0.45F)
                && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.MOB_FREEZE)) {
            int count = triggerMobFreeze(player);
            if (count > 0) {
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.MOB_FREEZE, 9.0F, 20 * 16);
            }
            state.freezeCooldown = ModConfig.scaleCooldownTicks(count > 0
                    ? (20 * ((siegeStage ? 115 : 185) + random.nextInt(95)))
                    : (20 * 35));
        }

        // 4. Сталкер UnseenEntity в 25–40 блоках
        if (state.stalkerCooldown <= 0
                && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.STALKER_DISTANT)) {
            UnseenEntity stalker = spawnStalker(player, false, 25.0D, 40.0D, false);
            if (stalker != null) {
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.STALKER_DISTANT, 12.0F, 20 * 20);
            }
            state.stalkerCooldown = ModConfig.scaleCooldownTicks(stalker != null
                    ? (20 * ((siegeStage ? 100 : 135) + random.nextInt(95)))
                    : (20 * 30));
        }

        // 5. Заражение мира (микро-структуры — на стадии «Осада», дни 10–14)
        if (siegeStage && effectiveDay >= data.getLastCorruptionDay() + 1
                && world == overworld && player.tickCount % 200 == 0) {
            if (triggerWorldCorruption(player)) {
                data.setLastCorruptionDay(effectiveDay + random.nextInt(2));
            }
        }

        // 6. Табличка с красным текстом у кровати/базы игрока
        if (effectiveDay >= 6 && effectiveDay >= data.getLastSignDay() + (siegeStage ? 1 : 2)
                && player.tickCount % 240 == 0) {
            if (placeCreepySignNearBase(player, effectiveDay)) {
                data.setLastSignDay(effectiveDay);
            }
        }

        // 7. Психологические приёмы: FakeAdvancementToast, записка, ложные выпады / насильный поворот
        if (state.psychEventCooldown <= 0) {
            if (!siegeStage) {
                int roll = random.nextInt(3);
                if (roll == 0) {
                    triggerFakeAdvancement(player);
                } else if (roll == 1) {
                    giveDisappearingNote(player);
                } else {
                    Day15NightmareHandler.spawnHallucination(player);
                }
            } else {
                int roll = random.nextInt(4);
                if (roll == 0) {
                    triggerForcedTurnBehind(player);
                } else if (roll == 1) {
                    triggerFakeAdvancement(player);
                } else if (roll == 2) {
                    giveDisappearingNote(player);
                } else {
                    Day15NightmareHandler.spawnHallucination(player);
                }
            }
            state.psychEventCooldown = ModConfig.scaleCooldownTicks(
                    20 * ((siegeStage ? 140 : 200) + random.nextInt(120))
            );
        }

        // 7b. Тихий психологический газлайтинг базы за спиной игрока
        if (state.paranoiaCooldown <= 0) {
            if (siegeStage && ctx.zone == EnvironmentAnalyzer.ZoneType.ENCLOSED_HOUSE && ctx.isNight
                    && ModConfig.isCinematicSequencesEnabled()
                    && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.CABIN_SIEGE)
                    && random.nextFloat() < 0.42F
                    && CabinSiegeSequence.start(player, false)) {
                state.paranoiaCooldown = ModConfig.scaleCooldownTicks(20 * (160 + random.nextInt(120)));
            } else if (WorldParanoiaDirector.triggerParanoiaEvent(player, false)) {
                HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.PARANOIA_GASLIGHT, 9.0F, 20 * 18);
                state.paranoiaCooldown = ModConfig.scaleCooldownTicks(
                        20 * ((siegeStage ? 145 : 210) + random.nextInt(120))
                );
            } else {
                state.paranoiaCooldown = 20 * 45;
            }
        }

        // 8. Трекер "I SEE YOU" (дни 5–9 преимущественно ложные выпады; дни 10–14 полноценные 50/50)
        if (state.iSeeYouCheckCooldown <= 0 && ISeeYouTracker.canStartAutomatically(player.getUUID())) {
            boolean inDarkness = getEffectiveLightLevel(world, player) < 7;
            boolean inCave = player.getY() < 52.0D && !world.canSeeSky(player.blockPosition());
            boolean isNight = world.isNight();

            float chance = siegeStage ? 0.11F : 0.05F;
            if (isNight) {
                chance += 0.08F;
            }
            if (inDarkness) {
                chance += 0.10F;
            }
            if (inCave) {
                chance += 0.12F;
            }

            if (random.nextFloat() < chance
                    && HorrorPacingEngine.canTriggerScene(player.getUUID(), HorrorPacingEngine.SceneType.I_SEE_YOU)) {
                ISeeYouTracker.FinaleMode mode = (!siegeStage && random.nextFloat() < 0.75F)
                        ? ISeeYouTracker.FinaleMode.FAKE
                        : ISeeYouTracker.FinaleMode.RANDOM;
                if (ISeeYouTracker.start(player, mode, false)) {
                    HorrorPacingEngine.recordScene(player, HorrorPacingEngine.SceneType.I_SEE_YOU, 22.0F, 20 * 40);
                }
            }
            state.iSeeYouCheckCooldown = ModConfig.scaleCooldownTicks(20 * (siegeStage ? 45 : 65));
        }
    }

    // ==================== СЛУХОВЫЕ ТРИГГЕРЫ ДЛЯ БЕЗУМНЫХ МОНСТРОВ ====================

    @SubscribeEvent
    public static void onPlayerBreakBlockNoise(BlockEvent.BreakEvent event) {
        if (event.getWorld() instanceof ServerWorld && event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) event.getPlayer();
            SubterraneanEchoSystem.onBlockBroken(sp, event.getPos(), event.getState());
            FrenziedEntity.alertSoundNearby(
                    (ServerWorld) event.getWorld(),
                    event.getPos(),
                    26.0D,
                    sp
            );
            alertUnseenInvestigateNearby((ServerWorld) event.getWorld(), event.getPos(), 18.0D);
        }
    }

    private static void alertUnseenInvestigateNearby(ServerWorld world, BlockPos soundPos, double radius) {
        double rSq = radius * radius;
        List<UnseenEntity> list = world.getEntitiesOfClass(
                UnseenEntity.class,
                new AxisAlignedBB(soundPos).inflate(radius),
                e -> e.isAlive() && e.isStalkingMode() && !e.isPassiveObserveOnly()
                        && e.distanceToSqr(soundPos.getX() + 0.5D, soundPos.getY() + 0.5D, soundPos.getZ() + 0.5D) <= rSq
        );
        for (UnseenEntity u : list) {
            u.triggerInvestigate(soundPos);
        }
    }

    @SubscribeEvent
    public static void onPlayerPlaceBlockNoise(BlockEvent.EntityPlaceEvent event) {
        if (event.getWorld() instanceof ServerWorld && event.getEntity() instanceof ServerPlayerEntity) {
            FrenziedEntity.alertSoundNearby(
                    (ServerWorld) event.getWorld(),
                    event.getPos(),
                    22.0D,
                    (ServerPlayerEntity) event.getEntity()
            );
        }
    }

    @SubscribeEvent
    public static void onBlockSpawnEggInSpawner(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld() == null || event.getPos() == null || event.getItemStack().isEmpty()) {
            return;
        }
        if (!(event.getWorld().getBlockState(event.getPos()).getBlock() instanceof SpawnerBlock)) {
            return;
        }
        Item item = event.getItemStack().getItem();
        if (item == ModItems.UNSEEN_SPAWN_EGG.get()
                || item == ModItems.FRENZIED_SPAWN_EGG.get()
                || item == ModItems.HORROR_GOD_SPAWN_EGG.get()) {
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.FAIL);
        }
    }

    public static boolean isHorrorEntity(@Nullable Entity entity) {
        return entity != null && (ModEntities.HORRORS_TAG.contains(entity.getType())
                || entity instanceof com.theunseen.entity.ai.AbstractAdvancedHorrorEntity
                || entity instanceof UnseenEntity
                || entity instanceof FrenziedEntity
                || entity instanceof HorrorGodEntity
                || entity instanceof com.theunseen.entity.CrawlerEntity
                || entity instanceof com.theunseen.entity.MimicEntity
                || entity instanceof com.theunseen.entity.WatcherEntity);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() == null || event.getItemStack().isEmpty()) {
            return;
        }
        if (event.getItemStack().getItem() == Items.NAME_TAG && isHorrorEntity(event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.FAIL);
        }
    }

    public static boolean isDay15NightmareActive(@Nullable ServerWorld overworld) {
        if (overworld == null || overworld.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        int effectiveDay = getEffectiveProgressionDay(overworld);
        int nightmareStart = ModConfig.getNightmareDayInterval();
        return !data.isCurseCleared()
                && !data.isParkourActive()
                && effectiveDay >= nightmareStart
                && effectiveDay < ModConfig.getFinalParkourDay()
                && (!data.isPendingNightmare() || data.isDay15Announced());
    }

    private static boolean isImmersionBreakingNight15Mob(@Nullable Entity entity) {
        return entity instanceof PhantomEntity
                || entity instanceof WanderingTraderEntity
                || entity instanceof TraderLlamaEntity;
    }

    @SubscribeEvent
    public static void onDay15CheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        if (!isImmersionBreakingNight15Mob(event.getEntityLiving())) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        ServerWorld overworld = (world.getServer() != null) ? world.getServer().getLevel(World.OVERWORLD) : null;
        if (isDay15NightmareActive(overworld)) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onDay15EntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide || !(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        if (!isImmersionBreakingNight15Mob(event.getEntity())) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        ServerWorld overworld = (world.getServer() != null) ? world.getServer().getLevel(World.OVERWORLD) : null;
        if (isDay15NightmareActive(overworld)) {
            event.setCanceled(true);
        }
    }

    public static boolean hasDualRayLineOfSight(LivingEntity viewer, Entity target, RayTraceContext.BlockMode blockMode) {
        if (viewer == null || target == null || viewer.level == null || viewer.level != target.level) {
            return false;
        }
        Vector3d eyeFrom = viewer.getEyePosition(1.0F);
        Vector3d eyeTo = target.getEyePosition(1.0F);
        BlockRayTraceResult eyeHit = viewer.level.clip(new RayTraceContext(
                eyeFrom, eyeTo, blockMode, RayTraceContext.FluidMode.NONE, viewer
        ));
        if (eyeHit.getType() == RayTraceResult.Type.MISS) {
            return true;
        }
        Vector3d chestFrom = new Vector3d(viewer.getX(), viewer.getY(0.55D), viewer.getZ());
        Vector3d chestTo = new Vector3d(target.getX(), target.getY(0.55D), target.getZ());
        BlockRayTraceResult chestHit = viewer.level.clip(new RayTraceContext(
                chestFrom, chestTo, blockMode, RayTraceContext.FluidMode.NONE, viewer
        ));
        return chestHit.getType() == RayTraceResult.Type.MISS;
    }

    @SubscribeEvent
    public static void onPlayerInteractNoise(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isClientSide || !(event.getWorld() instanceof ServerWorld)
                || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        BlockState state = world.getBlockState(event.getPos());
        if (state.is(ModTags.STALKER_INTERACTABLE_DOORS)
                || state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof LeverBlock) {
            FrenziedEntity.alertSoundNearby(world, event.getPos(), 20.0D, (ServerPlayerEntity) event.getPlayer());
        }
    }

    @SubscribeEvent
    public static void onPlayerAttackNoise(AttackEntityEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            FrenziedEntity.alertSoundNearby(player.getLevel(), player.blockPosition(), 22.0D, player);
        }
    }

    @SubscribeEvent
    public static void onPlayerShootBowNoise(ArrowLooseEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity && event.getCharge() >= 3) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            FrenziedEntity.alertSoundNearby(player.getLevel(), player.blockPosition(), 24.0D, player);
        }
    }

    // ==================== КОНТЕЙНЕРЫ И ЗАЩИТА ОТ СНА ====================

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        if (event.getPlayer().level.isClientSide || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        Container container = event.getContainer();
        if (!isWatchedContainer(container)) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (!isValidHorrorTarget(player) || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        if (player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }

        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        if (overworld == null || !ModGameRules.canUnseenSpawn(overworld)) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.isCurseCleared() || data.isParkourActive()) {
            return;
        }

        int effectiveDay = getEffectiveProgressionDay(overworld);
        if (effectiveDay >= 5 && ISeeYouTracker.canStartAutomatically(player.getUUID())) {
            float chance = (effectiveDay >= 15) ? 0.35F : ((effectiveDay >= 10) ? 0.22F : 0.14F);
            if (player.getRandom().nextFloat() < chance) {
                ISeeYouTracker.FinaleMode mode = (effectiveDay < 10 && player.getRandom().nextFloat() < 0.70F)
                        ? ISeeYouTracker.FinaleMode.FAKE
                        : ISeeYouTracker.FinaleMode.RANDOM;
                ISeeYouTracker.start(player, mode, false);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerSleepInBed(PlayerSleepInBedEvent event) {
        if (event.getPlayer().level.isClientSide || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (!isValidHorrorTarget(player) || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        if (player.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        ServerWorld overworld = player.getLevel().getServer().getLevel(World.OVERWORLD);
        if (overworld == null || !ModGameRules.canUnseenSpawn(overworld)) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.isCurseCleared()) {
            return;
        }

        int effectiveDay = getEffectiveProgressionDay(overworld);
        if (effectiveDay >= 5) {
            event.setResult(PlayerEntity.SleepResult.NOT_SAFE);
            if (ModConfig.isCinematicSequencesEnabled()
                    && BedsideNightmareSequence.start(player, event.getPos(), false)) {
                return;
            }
            player.sendMessage(
                    new TranslationTextComponent("message.theunseen.cannot_sleep")
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
            player.addEffect(new EffectInstance(Effects.BLINDNESS, 30, 0, false, true)); // 1.5 сек

            // Мимолётный спавн силуэта рядом с кроватью (исчезает через 1.5 сек)
            BlockPos bedPos = event.getPos();
            ServerWorld world = player.getLevel();
            BlockPos spawnPos = findSafeGroundPos(world, bedPos.getX() + 2, bedPos.getY(), bedPos.getZ() + 2, 2);
            if (spawnPos != null) {
                UnseenEntity watcher = ModEntities.UNSEEN.get().create(world);
                if (watcher != null) {
                    watcher.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
                    watcher.setMode(UnseenEntity.MODE_STALKING);
                    watcher.setTargetPlayer(player);
                    watcher.setCustomMaxLifeTicks(32);
                    world.addFreshEntity(watcher);
                }
            }
            playPrivateSound(
                    player, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                    player.getX(), player.getY(), player.getZ(), 1.8F, 0.55F
            );
        }
    }

    private static boolean isWatchedContainer(Container container) {
        return container instanceof ChestContainer
                || container instanceof AbstractFurnaceContainer
                || container instanceof ShulkerBoxContainer
                || container instanceof DispenserContainer
                || container instanceof HopperContainer;
    }

    // ==================== МЕХАНИКИ ДНЕЙ 3–14 ====================

    public static void triggerFootstepsBehind(ServerPlayerEntity player) {
        ServerWorld level = player.getLevel();
        Vector3d forward = getHorizontalForward(player);
        double backX = -forward.x;
        double backZ = -forward.z;

        double[] distances = new double[]{4.2D, 3.4D, 2.7D, 2.0D};
        synchronized (SCHEDULED_FOOTSTEPS) {
            SCHEDULED_FOOTSTEPS.removeIf(step -> step.playerId.equals(player.getUUID()));
            for (int i = 0; i < distances.length; i++) {
                if (SCHEDULED_FOOTSTEPS.size() >= MAX_SCHEDULED_FOOTSTEPS) {
                    break;
                }
                double dist = distances[i];
                SCHEDULED_FOOTSTEPS.add(new ScheduledFootstep(
                        player.getUUID(),
                        level.dimension(),
                        player.getX() + backX * dist,
                        player.getY(),
                        player.getZ() + backZ * dist,
                        ModSounds.FOOTSTEP_ANOMALY.get(),
                        i * 15
                ));
            }
        }
    }

    public static boolean triggerWorldAnomalyOutOfSight(ServerPlayerEntity player) {
        ServerWorld level = player.getLevel();
        if (!canModifyWorldBlocks(level, null)) {
            return false;
        }
        BlockPos center = player.blockPosition();
        List<BlockPos> candidates = new ArrayList<BlockPos>();
        int radius = 12;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radius * radius) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.isLoaded(pos) || isInWorldSpawnProtection(level, pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (level.getBlockEntity(pos) != null && !isSilentlyExtinguishableLitBlock(state)) {
                        continue;
                    }
                    if (isAnomalyBlock(state) && isOutsidePlayerFov(player, pos)) {
                        candidates.add(pos.immutable());
                    }
                }
            }
        }

        if (candidates.isEmpty()) {
            return false;
        }

        BlockPos chosen = candidates.get(player.getRandom().nextInt(candidates.size()));
        if (!canModifyWorldBlocksAt(level, chosen, null)) {
            return false;
        }
        BlockState state = level.getBlockState(chosen);
        if (isSilentlyExtinguishableLitBlock(state)) {
            return trySilentlySnuffLitBlock(level, chosen, null);
        }
        if (!isSafeBreakableBlock(level, chosen, null)) {
            return false;
        }
        if (isTorch(state)) {
            return level.destroyBlock(chosen, true);
        }
        if (state.is(ModTags.STALKER_INTERACTABLE_DOORS)) {
            if (state.getBlock() instanceof DoorBlock) {
                DoorBlock door = (DoorBlock) state.getBlock();
                door.setOpen(level, state, chosen, !state.getValue(DoorBlock.OPEN));
                return true;
            }
            if (state.getBlock() instanceof FenceGateBlock) {
                boolean open = !state.getValue(FenceGateBlock.OPEN);
                level.setBlock(chosen, state.setValue(FenceGateBlock.OPEN, open), 10);
                return true;
            }
            if (state.getBlock() instanceof TrapDoorBlock) {
                boolean open = !state.getValue(TrapDoorBlock.OPEN);
                level.setBlock(chosen, state.setValue(TrapDoorBlock.OPEN, open), 10);
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static UnseenEntity spawnStalker(ServerPlayerEntity player, boolean force) {
        return spawnStalker(player, force, 25.0D, 40.0D, false);
    }

    @Nullable
    public static UnseenEntity spawnStalker(ServerPlayerEntity player, boolean force,
                                            double minDist, double maxDist, boolean passiveObserveOnly) {
        ServerWorld level = player.getLevel();
        if (!force && !ModConfig.isDimensionAllowed(level.dimension().location())
                && !NightmareRealmManager.NIGHTMARE_REALM.equals(level.dimension())) {
            return null;
        }
        if (!force && countActiveHorrorsNear(level, player.blockPosition(), 64.0D) >= ModConfig.getMaxHorrorsPerPlayer()) {
            return null;
        }
        int existingCount = countAliveUnseenForPlayer(level, player.getUUID(), Math.max(80.0D, maxDist + 24.0D));
        if (existingCount > 0) {
            if (!force) {
                return null;
            }
            despawnExcessUnseenForPlayer(level, player.getUUID(), null);
        }

        Random random = player.getRandom();
        Vector3d forward = getHorizontalForward(player);
        double baseAngle = Math.atan2(forward.z, forward.x);
        double span = Math.max(1.0D, maxDist - minDist);

        for (int attempt = 0; attempt < 40; attempt++) {
            double dist = minDist + random.nextDouble() * span;
            double angle = (attempt < 25)
                    ? (baseAngle + (random.nextDouble() - 0.5D) * Math.toRadians(140.0D))
                    : (random.nextDouble() * Math.PI * 2.0D);

            int sx = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
            int sz = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
            BlockPos pos = findSafeGroundPos(level, sx, MathHelper.floor(player.getY()), sz, 12);
            if (pos == null) {
                continue;
            }
            if (!force && !ModBiomeTags.canSpawnHorrors(level, pos)) {
                continue;
            }

            UnseenEntity unseen = ModEntities.UNSEEN.get().create(level);
            if (unseen == null) {
                return null;
            }
            float yaw = (float) (MathHelper.atan2(player.getZ() - (pos.getZ() + 0.5D),
                    player.getX() - (pos.getX() + 0.5D)) * (180.0D / Math.PI)) - 90.0F;
            unseen.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            unseen.yHeadRot = yaw;
            unseen.yBodyRot = yaw;
            unseen.setMode(UnseenEntity.MODE_STALKING);
            unseen.setPassiveObserveOnly(passiveObserveOnly);
            unseen.setTargetPlayer(player);
            if (level.addFreshEntity(unseen)) {
                grantAdvancement(player, ADV_FIRST_ENCOUNTER);
                return unseen;
            }
        }
        return null;
    }

    public static int triggerMobFreeze(ServerPlayerEntity player) {
        ServerWorld level = player.getLevel();
        List<MobEntity> peaceful = level.getEntitiesOfClass(
                MobEntity.class,
                player.getBoundingBox().inflate(20.0D),
                mob -> mob.isAlive() && !(mob instanceof IMob) && !(mob instanceof UnseenEntity)
        );
        int count = 0;
        for (MobEntity mob : peaceful) {
            if (FROZEN_MOBS.size() >= MAX_FROZEN_MOBS && !FROZEN_MOBS.containsKey(mob.getUUID())) {
                break;
            }
            if (mob.distanceToSqr(player) <= 400.0D) {
                FROZEN_MOBS.put(
                        mob.getUUID(),
                        new FrozenMobState(level.dimension(), player.getUUID(), FREEZE_DURATION_TICKS)
                );
                mob.getNavigation().stop();
                count++;
            }
        }
        return count;
    }

    /**
     * Заражение мира (30–50 блоков вне поля зрения):
     * 0 — дерево без листвы, 1 — обсидиановый столб (4 блока) с красным факелом, 2 — узкий тоннель 1x2 к базе.
     */
    public static boolean triggerWorldCorruption(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        if (!canModifyWorldBlocks(world, null)) {
            return false;
        }
        Random random = player.getRandom();
        Vector3d forward = getHorizontalForward(player);
        double backBaseAngle = Math.atan2(-forward.z, -forward.x);

        for (int attempt = 0; attempt < 15; attempt++) {
            double dist = 30.0D + random.nextDouble() * 20.0D;
            double angle = backBaseAngle + (random.nextDouble() - 0.5D) * Math.toRadians(130.0D);
            int x = MathHelper.floor(player.getX() + Math.cos(angle) * dist);
            int z = MathHelper.floor(player.getZ() + Math.sin(angle) * dist);
            BlockPos ground = findSafeGroundPos(world, x, MathHelper.floor(player.getY()), z, 14);
            if (ground == null || !isOutsidePlayerFov(player, ground) || !canModifyWorldBlocksAt(world, ground, null)) {
                continue;
            }

            int type = random.nextInt(3);
            if (type == 0) {
                // Ищем ближайшее дерево в радиусе 8 блоков и полностью удаляем всю листву
                if (stripNearestTreeLeaves(world, ground, 8)) {
                    return true;
                }
                // Фоллбэк: строим обсидиановый столб
                buildObsidianPillar(world, ground);
                return true;
            } else if (type == 1) {
                buildObsidianPillar(world, ground);
                return true;
            } else {
                carveCreepyTunnelTowards(world, ground, player.blockPosition());
                return true;
            }
        }
        return false;
    }

    private static boolean stripNearestTreeLeaves(ServerWorld world, BlockPos center, int radius) {
        boolean foundLog = false;
        BlockPos treeCenter = center;
        for (int dx = -radius; dx <= radius && !foundLog; dx++) {
            for (int dy = -2; dy <= 8 && !foundLog; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (world.isLoaded(p) && world.getBlockState(p).is(BlockTags.LOGS)) {
                        treeCenter = p.immutable();
                        foundLog = true;
                        break;
                    }
                }
            }
        }
        if (!foundLog) {
            return false;
        }
        int stripped = 0;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 10; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos p = treeCenter.offset(dx, dy, dz);
                    if (isSafeBreakableBlock(world, p, null) && world.getBlockState(p).is(BlockTags.LEAVES)) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        stripped++;
                    }
                }
            }
        }
        return stripped > 0;
    }

    private static void buildObsidianPillar(ServerWorld world, BlockPos base) {
        for (int h = 0; h < 4; h++) {
            BlockPos p = base.above(h);
            if (!world.isLoaded(p) || !canModifyWorldBlocksAt(world, p, null)) {
                return;
            }
            BlockState existing = world.getBlockState(p);
            if (existing.hasTileEntity() || world.getBlockEntity(p) != null
                    || existing.getDestroySpeed(world, p) < 0.0F
                    || existing.is(BlockTags.WITHER_IMMUNE)) {
                return;
            }
        }
        BlockPos top = base.above(4);
        if (!world.isLoaded(top) || !canModifyWorldBlocksAt(world, top, null)) {
            return;
        }
        BlockState topState = world.getBlockState(top);
        if (topState.hasTileEntity() || world.getBlockEntity(top) != null
                || topState.getDestroySpeed(world, top) < 0.0F
                || topState.is(BlockTags.WITHER_IMMUNE)) {
            return;
        }
        for (int h = 0; h < 4; h++) {
            world.setBlock(base.above(h), Blocks.OBSIDIAN.defaultBlockState(), 3);
        }
        world.setBlock(top, Blocks.REDSTONE_TORCH.defaultBlockState(), 3);
    }

    private static boolean isCarvableNaturalBlock(ServerWorld world, BlockPos pos) {
        if (!isSafeBreakableBlock(world, pos, null)) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        return state.is(Blocks.STONE)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.SANDSTONE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TERRACOTTA);
    }

    private static void carveCreepyTunnelTowards(ServerWorld world, BlockPos start, BlockPos target) {
        int dx = Integer.compare(target.getX(), start.getX());
        int dz = Integer.compare(target.getZ(), start.getZ());
        if (Math.abs(target.getX() - start.getX()) >= Math.abs(target.getZ() - start.getZ())) {
            dz = 0;
            if (dx == 0) {
                dx = 1;
            }
        } else {
            dx = 0;
            if (dz == 0) {
                dz = 1;
            }
        }

        BlockPos cursor = start.below(2);
        for (int step = 0; step < 12; step++) {
            BlockPos foot = cursor.offset(dx * step, 0, dz * step);
            BlockPos head = foot.above();
            if (foot.getY() > 5) {
                if (isCarvableNaturalBlock(world, foot)) {
                    world.setBlock(foot, Blocks.AIR.defaultBlockState(), 3);
                }
                if (isCarvableNaturalBlock(world, head)) {
                    world.setBlock(head, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    /**
     * Ставит дубовую табличку рядом с кроватью/базой игрока с красным текстом.
     */
    public static boolean placeCreepySignNearBase(ServerPlayerEntity player, int effectiveDay) {
        ServerWorld world = player.getLevel();
        if (!canModifyWorldBlocks(world, null)) {
            return false;
        }
        BlockPos anchor = (player.getRespawnDimension() == world.dimension()) ? player.getRespawnPosition() : null;
        if (anchor == null || anchor.distSqr(player.blockPosition()) > 64.0D * 64.0D) {
            anchor = player.blockPosition();
        }

        Random random = player.getRandom();
        BlockPos chosen = null;
        for (int attempt = 0; attempt < 24; attempt++) {
            int dx = random.nextInt(15) - 7;
            int dz = random.nextInt(15) - 7;
            if (dx * dx + dz * dz < 9) {
                continue;
            }
            BlockPos candidate = findSafeGroundPos(world, anchor.getX() + dx, anchor.getY(), anchor.getZ() + dz, 4);
            if (candidate != null
                    && canModifyWorldBlocksAt(world, candidate, null)
                    && world.isLoaded(candidate)
                    && world.isEmptyBlock(candidate)
                    && world.getBlockState(candidate.below()).isFaceSturdy(world, candidate.below(), Direction.UP)) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            return false;
        }

        int rotation = random.nextInt(16);
        BlockState signState = Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rotation);
        world.setBlock(chosen, signState, 3);

        TileEntity tile = world.getBlockEntity(chosen);
        if (tile instanceof SignTileEntity) {
            SignTileEntity sign = (SignTileEntity) tile;
            int daysLeft = Math.max(0, 20 - effectiveDay);
            int variant = random.nextInt(3);

            ITextComponent line1;
            ITextComponent line2;
            if (variant == 0) {
                line1 = new StringTextComponent("ОН СМОТРИТ").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
                line2 = new StringTextComponent("НЕ ОБОРАЧИВАЙСЯ").withStyle(TextFormatting.RED);
            } else if (variant == 1) {
                line1 = new StringTextComponent("НЕ СПИ").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
                line2 = new StringTextComponent("ОН УЖЕ РЯДОМ").withStyle(TextFormatting.RED);
            } else {
                line1 = new StringTextComponent("ОСТАЛОСЬ " + daysLeft + " ДНЕЙ").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
                line2 = new StringTextComponent("ТЫ НЕ УСПЕЕШЬ").withStyle(TextFormatting.RED);
            }

            // Используем сериализацию NBT таблички — 100% надёжно на всех патчах 1.16.5 + сразу красит текст в красный
            CompoundNBT nbt = sign.save(new CompoundNBT());
            nbt.putString("Color", "red");
            nbt.putString("Text1", ITextComponent.Serializer.toJson(new StringTextComponent("")));
            nbt.putString("Text2", ITextComponent.Serializer.toJson(line1));
            nbt.putString("Text3", ITextComponent.Serializer.toJson(line2));
            nbt.putString("Text4", ITextComponent.Serializer.toJson(new StringTextComponent("")));
            sign.load(signState, nbt);
            sign.setChanged();
            world.sendBlockUpdated(chosen, signState, signState, 3);
            return true;
        }
        return false;
    }

    /**
     * Насильный поворот камеры: спавнит силуэт прямо за спиной и на 0.4 сек резко оборачивает камеру на него.
     */
    public static boolean triggerForcedTurnBehind(ServerPlayerEntity player) {
        ServerWorld world = player.getLevel();
        Vector3d forward = getHorizontalForward(player);
        double bx = player.getX() - forward.x * 3.2D;
        double bz = player.getZ() - forward.z * 3.2D;
        BlockPos pos = findSafeGroundPos(world, MathHelper.floor(bx), MathHelper.floor(player.getY()), MathHelper.floor(bz), 2);

        double spawnX = (pos != null) ? (pos.getX() + 0.5D) : bx;
        double spawnY = (pos != null) ? pos.getY() : player.getY();
        double spawnZ = (pos != null) ? (pos.getZ() + 0.5D) : bz;

        UnseenEntity stalker = ModEntities.UNSEEN.get().create(world);
        if (stalker == null) {
            return false;
        }

        float yaw = (float) (MathHelper.atan2(player.getZ() - spawnZ, player.getX() - spawnX) * (180.0D / Math.PI)) - 90.0F;
        stalker.moveTo(spawnX, spawnY, spawnZ, yaw, 0.0F);
        stalker.yHeadRot = yaw;
        stalker.yBodyRot = yaw;
        stalker.setMode(UnseenEntity.MODE_STALKING);
        stalker.setTargetPlayer(player);
        stalker.setCustomMaxLifeTicks(14); // Исчезает сразу после 0.4с поворота камеры
        world.addFreshEntity(stalker);

        ModNetworking.sendToPlayer(player, new ForcedLookPacket(spawnX, spawnY + 2.2D, spawnZ, 8)); // 0.4 сек
        playPrivateSound(
                player, ModSounds.STATIC_HIT.get(), SoundCategory.HOSTILE,
                spawnX, spawnY + 1.8D, spawnZ, 1.8F, 0.52F
        );
        return true;
    }

    /**
     * Фейковое достижение в правом верхнем углу экрана: «Он уже в доме».
     */
    public static void triggerFakeAdvancement(ServerPlayerEntity player) {
        ModNetworking.sendToPlayer(player, new FakeAdvancementPacket(
                new TranslationTextComponent("toast.theunseen.fake_advancement.title"),
                new TranslationTextComponent("toast.theunseen.fake_advancement.description")
        ));
        playPrivateSound(
                player, ModSounds.WHISPER.get(), SoundCategory.HOSTILE,
                player.getX(), player.getY(), player.getZ(), 1.3F, 0.65F
        );
    }

    /**
     * Подбрасывает в свободный слот записку с красным именем «НЕ ОБОРАЧИВАЙСЯ» (автоудаление через 10 сек).
     */
    public static boolean giveDisappearingNote(ServerPlayerEntity player) {
        int freeSlot = player.inventory.getFreeSlot();
        if (freeSlot < 0) {
            return false;
        }

        ItemStack note = new ItemStack(Items.PAPER);
        note.setHoverName(new TranslationTextComponent("item.theunseen.cursed_note")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD));
        CompoundNBT tag = note.getOrCreateTag();
        tag.putLong(NOTE_EXPIRY_TAG, player.getLevel().getGameTime() + 200L); // 10 секунд

        player.inventory.setItem(freeSlot, note);
        playPrivateSound(
                player, ModSounds.WHISPER.get(), SoundCategory.PLAYERS,
                player.getX(), player.getY(), player.getZ(), 1.0F, 0.72F
        );
        return true;
    }

    private static int getPrivateSoundMinCooldownTicks(ResourceLocation soundId) {
        if (soundId == null) {
            return 0;
        }
        if (ModSounds.HEARTBEAT.getId().equals(soundId)) {
            return 15;
        }
        if (ModSounds.FOOTSTEP_ANOMALY.getId().equals(soundId)) {
            return 15;
        }
        if (ModSounds.WHISPER.getId().equals(soundId)) {
            return 30;
        }
        if (ModSounds.STATIC_HIT.getId().equals(soundId) || ModSounds.SCREAMER.getId().equals(soundId)) {
            return 20;
        }
        return 0;
    }

    public static void playPrivateSound(ServerPlayerEntity player, SoundEvent sound, SoundCategory category,
                                        double x, double y, double z, float volume, float pitch) {
        if (player == null || player.connection == null || sound == null || player.getLevel() == null) {
            return;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || !Float.isFinite(volume) || !Float.isFinite(pitch)) {
            return;
        }
        ResourceLocation soundId = sound.getRegistryName();
        int minCooldown = getPrivateSoundMinCooldownTicks(soundId);
        if (minCooldown > 0 && soundId != null) {
            long now = player.getLevel().getGameTime();
            Map<ResourceLocation, Long> perPlayer = PRIVATE_SOUND_COOLDOWNS.computeIfAbsent(
                    player.getUUID(), k -> new ConcurrentHashMap<ResourceLocation, Long>()
            );
            Long lastTick = perPlayer.get(soundId);
            if (lastTick != null && (now - lastTick) >= 0L && (now - lastTick) < minCooldown) {
                return;
            }
            if (perPlayer.size() >= MAX_SOUND_COOLDOWNS_PER_PLAYER && !perPlayer.containsKey(soundId)) {
                perPlayer.clear();
            }
            perPlayer.put(soundId, now);
        }
        player.connection.send(new SPlaySoundEffectPacket(sound, category, x, y, z, volume, pitch));
    }

    private static void cleanupExpiredNotes(ServerPlayerEntity player) {
        long now = player.getLevel().getGameTime();
        boolean changed = false;
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            ItemStack stack = player.inventory.getItem(i);
            if (isExpiredCursedNote(stack, now)) {
                player.inventory.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        ItemStack carried = player.inventory.getCarried();
        if (isExpiredCursedNote(carried, now)) {
            player.inventory.setCarried(ItemStack.EMPTY);
            changed = true;
        }
        if (changed) {
            player.inventory.setChanged();
        }
    }

    private static boolean isExpiredCursedNote(ItemStack stack, long now) {
        if (stack.isEmpty() || stack.getItem() != Items.PAPER || !stack.hasTag()) {
            return false;
        }
        CompoundNBT tag = stack.getTag();
        return tag != null && tag.contains(NOTE_EXPIRY_TAG) && now >= tag.getLong(NOTE_EXPIRY_TAG);
    }

    // ==================== RAYCAST ВЗГЛЯДА И ВСПОМОГАТЕЛЬНЫЕ ТИКИ ====================

    private static void checkPlayerGaze(ServerPlayerEntity player, PlayerRuntimeState state) {
        if (player.tickCount % 2 != 0) {
            return;
        }
        ServerWorld level = player.getLevel();
        List<UnseenEntity> stalkers = level.getEntitiesOfClass(
                UnseenEntity.class,
                player.getBoundingBox().inflate(GAZE_MAX_RANGE),
                e -> e.isAlive() && e.isStalkingMode()
        );
        if (stalkers.isEmpty()) {
            state.gazeTicks = 0;
            state.gazedEntityId = null;
            return;
        }

        Vector3d eyePos = player.getEyePosition(1.0F);
        Vector3d lookVec = player.getViewVector(1.0F);
        Vector3d rayEnd = eyePos.add(lookVec.scale(GAZE_MAX_RANGE));

        UnseenEntity lookedAt = null;
        double closestDistSq = GAZE_MAX_RANGE * GAZE_MAX_RANGE;

        for (UnseenEntity candidate : stalkers) {
            Optional<Vector3d> hitOpt = candidate.getBoundingBox().inflate(0.25D).clip(eyePos, rayEnd);
            if (!hitOpt.isPresent()) {
                continue;
            }
            Vector3d hitPoint = hitOpt.get();
            double hitDistSq = eyePos.distanceToSqr(hitPoint);
            if (hitDistSq >= closestDistSq) {
                continue;
            }

            BlockRayTraceResult blockHit = level.clip(new RayTraceContext(
                    eyePos, hitPoint, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, player
            ));
            boolean clear = blockHit.getType() == RayTraceResult.Type.MISS
                    || blockHit.getLocation().distanceToSqr(eyePos) >= hitDistSq - 0.5D;
            if (clear) {
                closestDistSq = hitDistSq;
                lookedAt = candidate;
            }
        }

        if (lookedAt != null) {
            if (lookedAt.getUUID().equals(state.gazedEntityId)) {
                state.gazeTicks += 2;
            } else {
                state.gazedEntityId = lookedAt.getUUID();
                state.gazeTicks = 2;
            }

            if (state.gazeTicks >= GAZE_TRIGGER_TICKS) {
                lookedAt.vanishWithSmoke(true);
                state.gazeTicks = 0;
                state.gazedEntityId = null;
            }
        } else {
            state.gazeTicks = 0;
            state.gazedEntityId = null;
        }
    }

    private static void updateStillCounter(ServerPlayerEntity player, PlayerRuntimeState state) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        boolean onGround = player.isOnGround();

        if (!state.hasLastPos) {
            state.hasLastPos = true;
            state.lastX = x;
            state.lastY = y;
            state.lastZ = z;
            state.wasOnGround = onGround;
            state.stillTicks = 0;
            return;
        }
        double dx = x - state.lastX;
        double dy = y - state.lastY;
        double dz = z - state.lastZ;
        double horizSq = dx * dx + dz * dz;

        if (horizSq + dy * dy < 0.0004D) {
            state.stillTicks++;
        } else {
            state.stillTicks = 0;
        }

        // Пассивный слух безумных монстров: бег, ходьба без Shift и прыжки/приземления создают шум!
        if (!player.isCreative() && !player.isSpectator() && player.tickCount % 3 == 0) {
            boolean justLanded = !state.wasOnGround && onGround && dy < -0.05D;
            if (justLanded) {
                FrenziedEntity.alertSoundNearby(player.getLevel(), player.blockPosition(), 20.0D, player);
            } else if (player.isSprinting() && horizSq > 0.014D) {
                FrenziedEntity.alertSoundNearby(player.getLevel(), player.blockPosition(), 24.0D, player);
            } else if (!player.isShiftKeyDown() && horizSq > 0.009D) {
                FrenziedEntity.alertSoundNearby(player.getLevel(), player.blockPosition(), 15.0D, player);
            }
        }

        state.lastX = x;
        state.lastY = y;
        state.lastZ = z;
        state.wasOnGround = onGround;
    }

    private static void tickScheduledFootsteps(MinecraftServer server) {
        List<ScheduledFootstep> due = new ArrayList<ScheduledFootstep>();
        synchronized (SCHEDULED_FOOTSTEPS) {
            Iterator<ScheduledFootstep> it = SCHEDULED_FOOTSTEPS.iterator();
            while (it.hasNext()) {
                ScheduledFootstep step = it.next();
                step.delayTicks--;
                if (step.delayTicks <= 0) {
                    due.add(step);
                    it.remove();
                }
            }
        }
        for (ScheduledFootstep step : due) {
            ServerWorld world = server.getLevel(step.dimension);
            ServerPlayerEntity player = server.getPlayerList().getPlayer(step.playerId);
            if (world != null && player != null && player.getLevel() == world) {
                playPrivateSound(
                        player, step.sound, SoundCategory.HOSTILE,
                        step.x, step.y, step.z,
                        0.95F, 0.80F + world.random.nextFloat() * 0.18F
                );
            }
        }
    }

    private static void tickFrozenMobs(MinecraftServer server) {
        Iterator<Map.Entry<UUID, FrozenMobState>> it = FROZEN_MOBS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, FrozenMobState> entry = it.next();
            FrozenMobState state = entry.getValue();
            state.remainingTicks--;

            ServerWorld world = server.getLevel(state.dimension);
            if (world == null || state.remainingTicks <= 0) {
                it.remove();
                continue;
            }

            Entity entity = world.getEntity(entry.getKey());
            ServerPlayerEntity target = server.getPlayerList().getPlayer(state.targetPlayerId);
            if (!(entity instanceof MobEntity) || !entity.isAlive()
                    || target == null || !target.isAlive() || target.getLevel() != world) {
                it.remove();
                continue;
            }

            MobEntity mob = (MobEntity) entity;
            mob.getNavigation().stop();
            Vector3d vel = mob.getDeltaMovement();
            mob.setDeltaMovement(0.0D, Math.min(vel.y, 0.0D), 0.0D);
            mob.hurtMarked = true;

            double dx = target.getX() - mob.getX();
            double dy = target.getEyeY() - mob.getEyeY();
            double dz = target.getZ() - mob.getZ();
            double horizSq = dx * dx + dz * dz;
            if (horizSq + dy * dy <= 1.0E-6D) {
                continue;
            }
            double horiz = MathHelper.sqrt(horizSq);
            float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            float pitch = (float) (-(MathHelper.atan2(dy, horiz) * (180.0D / Math.PI)));
            if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
                continue;
            }

            mob.yRot = yaw;
            mob.yRotO = yaw;
            mob.yHeadRot = yaw;
            mob.yHeadRotO = yaw;
            mob.yBodyRot = yaw;
            mob.yBodyRotO = yaw;
            mob.xRot = MathHelper.clamp(pitch, -60.0F, 60.0F);
            mob.xRotO = mob.xRot;
            mob.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 180.0F, 180.0F);
        }
    }

    @Nullable
    public static void grantAdvancement(ServerPlayerEntity player, ResourceLocation advancementId) {
        if (player == null || advancementId == null || player.getLevel() == null) {
            return;
        }
        MinecraftServer server = player.getLevel().getServer();
        if (server == null) {
            return;
        }
        Advancement advancement = server.getAdvancements().getAdvancement(advancementId);
        if (advancement == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
        }
    }

    public static BlockPos findSafeGroundPos(ServerWorld level, int x, int baseY, int z, int maxDeltaY) {
        for (int dy = 0; dy <= maxDeltaY; dy++) {
            BlockPos up = new BlockPos(x, baseY + dy, z);
            if (isSafeGround(level, up)) {
                return up;
            }
            if (dy > 0) {
                BlockPos down = new BlockPos(x, baseY - dy, z);
                if (isSafeGround(level, down)) {
                    return down;
                }
            }
        }
        return null;
    }

    private static boolean isSafeGround(ServerWorld level, BlockPos pos) {
        if (pos.getY() < 2 || pos.getY() > 250 || !level.isLoaded(pos)) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (!below.getMaterial().isSolid() || below.getMaterial().isLiquid()) {
            return false;
        }
        if (level.getBlockState(pos).getMaterial().isLiquid()
                || level.getBlockState(pos.above()).getMaterial().isLiquid()) {
            return false;
        }
        AxisAlignedBB box = new AxisAlignedBB(
                pos.getX() + 0.2D, pos.getY(), pos.getZ() + 0.2D,
                pos.getX() + 0.8D, pos.getY() + 2.6D, pos.getZ() + 0.8D
        );
        return level.noCollision(box);
    }

    private static boolean isAnomalyBlock(BlockState state) {
        if (isSilentlyExtinguishableLitBlock(state) || isTorch(state)) {
            return true;
        }
        if (state.is(ModTags.STALKER_INTERACTABLE_DOORS)) {
            if (state.getBlock() instanceof DoorBlock) {
                return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
            }
            return true;
        }
        return false;
    }

    private static boolean isTorch(BlockState state) {
        return state.is(ModTags.STALKER_BREAKABLE_LIGHTS);
    }

    private static boolean isOutsidePlayerFov(ServerPlayerEntity player, BlockPos pos) {
        Vector3d lookRaw = player.getLookAngle();
        Vector3d toBlockRaw = Vector3d.atCenterOf(pos).subtract(player.getEyePosition(1.0F));
        if (lookRaw.lengthSqr() <= 1.0E-6D || toBlockRaw.lengthSqr() <= 1.0E-6D) {
            return false;
        }
        Vector3d look = lookRaw.normalize();
        Vector3d toBlock = toBlockRaw.normalize();
        return look.dot(toBlock) < 0.2D;
    }

    public static Vector3d getHorizontalForward(ServerPlayerEntity player) {
        Vector3d look = player.getLookAngle();
        double lenSq = look.x * look.x + look.z * look.z;
        if (lenSq > 1.0E-4D) {
            double inv = 1.0D / Math.sqrt(lenSq);
            return new Vector3d(look.x * inv, 0.0D, look.z * inv);
        }
        float rad = player.yRot * ((float) Math.PI / 180.0F);
        return new Vector3d(-MathHelper.sin(rad), 0.0D, MathHelper.cos(rad));
    }

    private static final class PlayerRuntimeState {
        private boolean hasLastPos = false;
        private double lastX, lastY, lastZ;
        private boolean wasOnGround = true;
        private int stillTicks = 0;

        private int gazeTicks = 0;
        @Nullable
        private UUID gazedEntityId = null;

        private int paranoiaLevel = 0;
        private boolean wasLoggedOutDuringChase = false;
        private boolean wasLoggedOutChaseAttack = false;
        private int pendingAntiRelogTicks = 0;

        private int lastFrenziedSpawnDay = 0;
        private int frenziedDailyDelay = 20 * 25;   // Первое появление через ~25 сек после входа в мир
        private int frenziedSpawnCooldown = 20 * 45;

        private int footstepCooldown = 20 * 60;
        private int worldAnomalyCooldown = 20 * 80;
        private int freezeCooldown = 20 * 110;
        private int stalkerCooldown = 20 * 90;
        private int psychEventCooldown = 20 * 140;
        private int paranoiaCooldown = 20 * 180;
        private int iSeeYouCheckCooldown = 20 * 70;

        private void tickCooldowns() {
            if (this.frenziedDailyDelay > 0) this.frenziedDailyDelay--;
            if (this.frenziedSpawnCooldown > 0) this.frenziedSpawnCooldown--;
            if (this.footstepCooldown > 0) this.footstepCooldown--;
            if (this.worldAnomalyCooldown > 0) this.worldAnomalyCooldown--;
            if (this.freezeCooldown > 0) this.freezeCooldown--;
            if (this.stalkerCooldown > 0) this.stalkerCooldown--;
            if (this.psychEventCooldown > 0) this.psychEventCooldown--;
            if (this.paranoiaCooldown > 0) this.paranoiaCooldown--;
            if (this.iSeeYouCheckCooldown > 0) this.iSeeYouCheckCooldown--;
        }

        private void saveToPlayer(ServerPlayerEntity player) {
            CompoundNBT tag = new CompoundNBT();
            tag.putInt("ParanoiaLevel", this.paranoiaLevel);
            tag.putBoolean("WasLoggedOutDuringChase", this.wasLoggedOutDuringChase);
            tag.putBoolean("WasLoggedOutChaseAttack", this.wasLoggedOutChaseAttack);
            tag.putInt("LastFrenziedSpawnDay", this.lastFrenziedSpawnDay);
            tag.putInt("FrenziedDailyDelay", this.frenziedDailyDelay);
            tag.putInt("FrenziedSpawnCooldown", this.frenziedSpawnCooldown);
            tag.putInt("FootstepCooldown", this.footstepCooldown);
            tag.putInt("WorldAnomalyCooldown", this.worldAnomalyCooldown);
            tag.putInt("FreezeCooldown", this.freezeCooldown);
            tag.putInt("StalkerCooldown", this.stalkerCooldown);
            tag.putInt("PsychEventCooldown", this.psychEventCooldown);
            tag.putInt("ParanoiaCooldown", this.paranoiaCooldown);
            tag.putInt("ISeeYouCheckCooldown", this.iSeeYouCheckCooldown);
            player.getPersistentData().put(PERSISTENT_DATA_KEY, tag);
        }

        private static PlayerRuntimeState loadFromPlayer(ServerPlayerEntity player) {
            PlayerRuntimeState state = new PlayerRuntimeState();
            CompoundNBT root = player.getPersistentData();
            if (!root.contains(PERSISTENT_DATA_KEY)) {
                return state;
            }
            CompoundNBT tag = root.getCompound(PERSISTENT_DATA_KEY);
            if (tag.contains("ParanoiaLevel")) state.paranoiaLevel = MathHelper.clamp(tag.getInt("ParanoiaLevel"), 0, 100);
            if (tag.contains("WasLoggedOutDuringChase")) state.wasLoggedOutDuringChase = tag.getBoolean("WasLoggedOutDuringChase");
            if (tag.contains("WasLoggedOutChaseAttack")) state.wasLoggedOutChaseAttack = tag.getBoolean("WasLoggedOutChaseAttack");
            if (tag.contains("LastFrenziedSpawnDay")) state.lastFrenziedSpawnDay = tag.getInt("LastFrenziedSpawnDay");
            if (tag.contains("FrenziedDailyDelay")) state.frenziedDailyDelay = Math.max(0, tag.getInt("FrenziedDailyDelay"));
            if (tag.contains("FrenziedSpawnCooldown")) state.frenziedSpawnCooldown = Math.max(0, tag.getInt("FrenziedSpawnCooldown"));
            if (tag.contains("FootstepCooldown")) state.footstepCooldown = Math.max(0, tag.getInt("FootstepCooldown"));
            if (tag.contains("WorldAnomalyCooldown")) state.worldAnomalyCooldown = Math.max(0, tag.getInt("WorldAnomalyCooldown"));
            if (tag.contains("FreezeCooldown")) state.freezeCooldown = Math.max(0, tag.getInt("FreezeCooldown"));
            if (tag.contains("StalkerCooldown")) state.stalkerCooldown = Math.max(0, tag.getInt("StalkerCooldown"));
            if (tag.contains("PsychEventCooldown")) state.psychEventCooldown = Math.max(0, tag.getInt("PsychEventCooldown"));
            if (tag.contains("ParanoiaCooldown")) state.paranoiaCooldown = Math.max(0, tag.getInt("ParanoiaCooldown"));
            if (tag.contains("ISeeYouCheckCooldown")) state.iSeeYouCheckCooldown = Math.max(0, tag.getInt("ISeeYouCheckCooldown"));
            return state;
        }
    }

    private static final class ScheduledFootstep {
        private final UUID playerId;
        private final RegistryKey<World> dimension;
        private final double x, y, z;
        private final SoundEvent sound;
        private int delayTicks;

        private ScheduledFootstep(UUID playerId, RegistryKey<World> dimension,
                                  double x, double y, double z, SoundEvent sound, int delayTicks) {
            this.playerId = playerId;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.sound = sound;
            this.delayTicks = delayTicks;
        }
    }

    private static final class FrozenMobState {
        private final RegistryKey<World> dimension;
        private final UUID targetPlayerId;
        private int remainingTicks;

        private FrozenMobState(RegistryKey<World> dimension, UUID targetPlayerId, int remainingTicks) {
            this.dimension = dimension;
            this.targetPlayerId = targetPlayerId;
            this.remainingTicks = remainingTicks;
        }
    }

    // ==================== ЖИВОЙ МИР, ЩИТ ИЗГНАННИКА, ФОНАРЬ БЕЗДНЫ И JUKEBOX ====================

    private static void tickLivingWorldFrostAndWolves(ServerPlayerEntity player) {
        ServerWorld sw = player.getLevel();
        if (sw == null) {
            return;
        }
        List<UnseenEntity> unseenNearby = sw.getEntitiesOfClass(
                UnseenEntity.class,
                player.getBoundingBox().inflate(24.0D),
                UnseenEntity::isAlive
        );
        if (unseenNearby.isEmpty()) {
            return;
        }

        UnseenEntity closest = unseenNearby.get(0);
        double bestSq = player.distanceToSqr(closest);
        for (int i = 1; i < unseenNearby.size(); i++) {
            UnseenEntity u = unseenNearby.get(i);
            double dSq = player.distanceToSqr(u);
            if (dSq < bestSq) {
                bestSq = dSq;
                closest = u;
            }
        }

        // 1. Прирученные волки рычат и смотрят строго в сторону сталкера (даже за окном)
        if ((player.tickCount % 36) == 0) {
            List<net.minecraft.entity.passive.WolfEntity> wolves = sw.getEntitiesOfClass(
                    net.minecraft.entity.passive.WolfEntity.class,
                    player.getBoundingBox().inflate(14.0D),
                    w -> w.isAlive() && w.isTame()
            );
            for (net.minecraft.entity.passive.WolfEntity wolf : wolves) {
                wolf.getLookControl().setLookAt(closest, 40.0F, 40.0F);
                sw.playSound(
                        null, wolf.getX(), wolf.getY() + 0.5D, wolf.getZ(),
                        net.minecraft.util.SoundEvents.WOLF_GROWL, SoundCategory.NEUTRAL,
                        1.05F, 0.72F + sw.random.nextFloat() * 0.16F
                );
            }
        }

        // 2. Пар изо рта игрока и корка тающего инея FROSTED_ICE рядом с UnseenEntity (<= 14 блоков)
        if (bestSq <= 14.0D * 14.0D) {
            Vector3d look = player.getLookAngle();
            Vector3d mouth = player.getEyePosition(1.0F).add(look.scale(0.32D)).subtract(0.0D, 0.16D, 0.0D);
            sw.sendParticles(
                    ParticleTypes.CLOUD,
                    mouth.x, mouth.y, mouth.z,
                    2, 0.05D, 0.03D, 0.05D, 0.012D
            );
            if (sw.random.nextFloat() < 0.25F) {
                BlockPos center = player.blockPosition();
                for (int attempt = 0; attempt < 6; attempt++) {
                    BlockPos waterPos = center.offset(
                            sw.random.nextInt(13) - 6,
                            sw.random.nextInt(5) - 2,
                            sw.random.nextInt(13) - 6
                    );
                    if (!canModifyWorldBlocksAt(sw, waterPos, null) || !sw.isLoaded(waterPos)) {
                        continue;
                    }
                    BlockState ws = sw.getBlockState(waterPos);
                    if (ws.is(Blocks.WATER) && ws.getFluidState().isSource()
                            && sw.isEmptyBlock(waterPos.above())) {
                        sw.setBlockAndUpdate(waterPos, Blocks.FROSTED_ICE.defaultBlockState());
                        sw.getBlockTicks().scheduleTick(waterPos, Blocks.FROSTED_ICE, 60 + sw.random.nextInt(60));
                        break;
                    }
                }
            }
        }
    }

    private static void tickCursedJukeboxAtmosphere(ServerPlayerEntity player) {
        ServerWorld sw = player.getLevel();
        if (sw == null) {
            return;
        }
        BlockPos center = player.blockPosition();
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!sw.isLoaded(cursor) || !sw.getBlockState(cursor).is(Blocks.JUKEBOX)) {
                        continue;
                    }
                    TileEntity te = sw.getBlockEntity(cursor);
                    if (!(te instanceof net.minecraft.tileentity.JukeboxTileEntity)) {
                        continue;
                    }
                    ItemStack rec = ((net.minecraft.tileentity.JukeboxTileEntity) te).getRecord();
                    if (rec.isEmpty()) {
                        continue;
                    }
                    Item recItem = rec.getItem();
                    boolean cursed = recItem == ModItems.CURSED_DISC_DAY1.get()
                            || recItem == ModItems.CURSED_DISC_MINE.get()
                            || recItem == ModItems.CURSED_DISC_DAY15.get();
                    if (cursed) {
                        sw.sendParticles(
                                ModParticles.SHADOW_SMOKE.get(),
                                cursor.getX() + 0.5D, cursor.getY() + 1.15D, cursor.getZ() + 0.5D,
                                4, 0.35D, 0.25D, 0.35D, 0.02D
                        );
                        if (sw.random.nextFloat() < 0.38F) {
                            ModNetworking.sendCinematicCue(
                                    player, com.theunseen.network.packet.CinematicCuePacket.CUE_GLITCH_BURST,
                                    14, 0.22F, 0
                            );
                        }
                        return;
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGH)
    public static void onWardShieldBlockAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.level.isClientSide || !player.isBlocking()) {
            return;
        }
        if (!(player.getUseItem().getItem() instanceof com.theunseen.item.WardShieldItem)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity) || !isHorrorEntity(attacker)) {
            return;
        }
        Vector3d toAttacker = attacker.position().subtract(player.position());
        Vector3d look = player.getLookAngle();
        double hSq = toAttacker.x * toAttacker.x + toAttacker.z * toAttacker.z;
        if (hSq > 1.0E-6D) {
            double inv = 1.0D / Math.sqrt(hSq);
            double dot = (toAttacker.x * inv) * look.x + (toAttacker.z * inv) * look.z;
            if (dot < -0.15D) {
                return;
            }
        }

        event.setCanceled(true);
        player.getUseItem().hurtAndBreak(2, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        ServerWorld sw = player.getLevel();
        double cx = player.getX();
        double cy = player.getY() + 1.0D;
        double cz = player.getZ();

        sw.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 18, 1.0D, 0.6D, 1.0D, 0.08D);
        sw.playSound(null, cx, cy, cz, ModSounds.EYE_ACTIVATE.get(), SoundCategory.PLAYERS, 1.4F, 1.45F);

        List<LivingEntity> pushed = sw.getEntitiesOfClass(
                LivingEntity.class, player.getBoundingBox().inflate(5.5D),
                e -> e.isAlive() && isHorrorEntity(e)
        );
        for (LivingEntity h : pushed) {
            Vector3d away = new Vector3d(h.getX() - cx, 0.0D, h.getZ() - cz);
            double lenSq = away.lengthSqr();
            if (lenSq > 1.0E-6D) {
                double inv = 1.0D / Math.sqrt(lenSq);
                h.setDeltaMovement(away.x * inv * 1.35D, 0.42D, away.z * inv * 1.35D);
                h.hurtMarked = true;
            }
            h.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, true));
            if (h instanceof FrenziedEntity) {
                ((FrenziedEntity) h).interruptFrenzyRush(50);
            }
        }
    }

    @SubscribeEvent
    public static void onAbyssalLanternParalysisCheck(net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) {
            return;
        }
        if (event.getPotionEffect() == null || event.getPotionEffect().getEffect() != ModEffects.DREAD_PARALYSIS.get()) {
            return;
        }
        PlayerEntity p = (PlayerEntity) event.getEntityLiving();
        if (!ModItems.ABYSSAL_LANTERN.isPresent()) {
            return;
        }
        Item lantern = ModItems.ABYSSAL_LANTERN.get();
        if (p.getMainHandItem().getItem() == lantern || p.getOffhandItem().getItem() == lantern) {
            event.setResult(Event.Result.DENY);
        }
    }
}
