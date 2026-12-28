package com.theunseen.dimension;

import com.theunseen.TheUnseenMod;
import com.theunseen.data.HorrorWorldData;
import com.theunseen.entity.SleeplessEntity;
import com.theunseen.entity.ai.PlayerEncounterMemory;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.horror.HorrorJournalData;
import com.theunseen.horror.RitualManager;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FALSE AWAKENING (The Sleepless signature mechanic).
 * Builds a stylized nightmare shelter inside a dedicated lane of
 * theunseen:nightmare_realm (X = -600 - slot*160, Y = 80, Z = 0).
 * Original base is NEVER modified or damaged!
 * Activation of all 3 Soul Lantern awakening anchors (or safe logout/death recovery)
 * returns the player cleanly to their saved bed position.
 */
public final class FalseAwakeningManager {

    private static final class Session {
        final BlockPos origin;
        final BlockPos[] anchors;
        int activatedMask = 0;

        Session(BlockPos origin, BlockPos[] anchors) {
            this.origin = origin;
            this.anchors = anchors;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<UUID, Session>();
    private static final Map<UUID, Long> COOLDOWN_TICKS = new ConcurrentHashMap<UUID, Long>();

    private FalseAwakeningManager() {
    }

    public static boolean isInFalseAwakening(UUID playerId) {
        return playerId != null && SESSIONS.containsKey(playerId);
    }

    public static void clearPlayer(UUID playerId) {
        if (playerId != null) {
            SESSIONS.remove(playerId);
        }
    }

    public static void clearAll() {
        SESSIONS.clear();
        COOLDOWN_TICKS.clear();
    }

    public static boolean tryStartFromSleep(ServerPlayerEntity player, BlockPos bedPos) {
        if (player == null || bedPos == null || isInFalseAwakening(player.getUUID())) {
            return false;
        }
        MinecraftServer server = player.getLevel().getServer();
        if (server == null) {
            return false;
        }
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return false;
        }
        if (!World.OVERWORLD.equals(player.getLevel().dimension()) || !overworld.isNight()
                || !player.isAlive() || player.blockPosition().distSqr(bedPos) > 9) return false;
        int effectiveDay = HorrorEventHandler.getEffectiveProgressionDay(overworld);
        if (effectiveDay < 10) {
            return false;
        }
        long now = overworld.getGameTime();
        Long last = COOLDOWN_TICKS.get(player.getUUID());
        if (last != null && (now - last) < 20L * 600L) {
            return false;
        }
        if (overworld.random.nextFloat() >= 0.22F) {
            return false;
        }
        return startNow(player, bedPos);
    }

    public static boolean startNow(ServerPlayerEntity player, BlockPos returnRefPos) {
        if (player == null || player.getLevel() == null || player.getLevel().getServer() == null) {
            return false;
        }
        MinecraftServer server = player.getLevel().getServer();
        ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (realm == null || overworld == null) {
            return false;
        }

        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (data.isParkourActive() || NightmareRealmManager.isInNightmareRealm(player)
                || SESSIONS.containsKey(player.getUUID())) return false;
        BlockPos savePos = (returnRefPos != null) ? returnRefPos : player.blockPosition();
        net.minecraft.util.RegistryKey<World> source = player.getLevel().dimension();
        float yaw = player.yRot, pitch = player.xRot;
        BlockPos origin = null;
        for (int slot = 0; slot < 16; slot++) {
            BlockPos candidate = new BlockPos(-600 - slot * 160, NightmareRealmManager.CORRIDOR_Y, 0);
            if (SESSIONS.values().stream().noneMatch(s -> s.origin.equals(candidate))) {
                origin = candidate;
                break;
            }
        }
        if (origin == null) return false;
        for (SleeplessEntity old : realm.getEntitiesOfClass(SleeplessEntity.class,
                new net.minecraft.util.math.AxisAlignedBB(origin).inflate(12), e -> e.isAlive())) old.remove();
        BlockPos[] anchors = buildWarpedShelterCopy(realm, origin, player.getLevel(), savePos);
        ServerPlayerEntity moved = NightmareRealmManager.safeTeleport(player, realm,
                origin.getX() + 2.5D, origin.getY() + 1.1D, origin.getZ() + 0.5D, 0, 0);
        if (moved == null || moved.getLevel() != realm) return false;
        player = moved;
        player.getPersistentData().putBoolean("TheUnseenFalseRoom", true);
        data.saveReturnPosition(player.getUUID(), source,
                savePos.getX() + 0.5D, savePos.getY() + 0.2D, savePos.getZ() + 0.5D,
                yaw, pitch);
        PlayerEncounterMemory.incrementFalseAwakening(player);
        COOLDOWN_TICKS.put(player.getUUID(), overworld.getGameTime());

        SESSIONS.put(player.getUUID(), new Session(origin, anchors));


        SleeplessEntity sleepless = ModEntities.SLEEPLESS.get().create(realm);
        if (sleepless != null) {
            sleepless.moveTo(origin.getX() + 6.5D, origin.getY() + 1.0D, origin.getZ() + 5.5D, 180.0F, 0.0F);
            realm.addFreshEntity(sleepless);
            data.unlockAdvancedJournalBit(player.getUUID(), HorrorJournalData.ADV_BIT_ENTITY_SLEEPLESS);
        }

        data.unlockAdvancedJournalBit(player.getUUID(), HorrorJournalData.ADV_BIT_FALSE_AWAKENING);
        HorrorEventHandler.grantAdvancement(player, new ResourceLocation(TheUnseenMod.MOD_ID, "survive_false_awakening"));
        RitualManager.syncJournal(player, data, false);
        realm.playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                ModSounds.SLEEPLESS_AWAKE.get(), SoundCategory.HOSTILE, 1.5F, 0.78F);
        player.sendMessage(new TranslationTextComponent("message.theunseen.false_awakening_start")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.ITALIC), Util.NIL_UUID);
        return true;
    }

    private static BlockPos[] buildWarpedShelterCopy(ServerWorld realm, BlockPos origin, ServerWorld source, BlockPos bed) {
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        // Stylized 15x6x13 interior with blacked-out windows, wrong doorway & corridor
        for (int x = -7; x <= 7; x++) {
            for (int z = -5; z <= 7; z++) {
                for (int y = 0; y <= 5; y++) {
                    BlockPos p = new BlockPos(ox + x, oy + y, oz + z);
                    boolean isFloor = (y == 0);
                    boolean isCeil = (y == 5);
                    boolean isWall = (x == -7 || x == 7 || z == -5 || z == 7);
                    if (isFloor) {
                        realm.setBlock(p, ((x + z) & 1) == 0 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState(), 2);
                    } else if (isCeil) {
                        realm.setBlock(p, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 2);
                    } else if (isWall) {
                        // Blacked-out warped windows
                        if (y == 2 && (x == -7 || x == 7) && (z == 0 || z == 2)) {
                            realm.setBlock(p, Blocks.BLACK_STAINED_GLASS.defaultBlockState(), 2);
                        } else {
                            realm.setBlock(p, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 2);
                        }
                    } else {
                        // Only passive finishes, with a fixed clear route from spawn to all anchors.
                        BlockPos from = bed.offset(x, y - 1, z);
                        net.minecraft.block.BlockState copy = Blocks.AIR.defaultBlockState();
                        if (!com.theunseen.horror.RememberDirector.aisle(x,z) && !(x==6 && z==5) && source.isLoaded(from)) {
                            net.minecraft.block.BlockState original = source.getBlockState(from);
                            net.minecraft.block.Block b = original.getBlock();
                            if (b instanceof net.minecraft.block.BedBlock) copy = Blocks.RED_WOOL.defaultBlockState();
                            else if (b instanceof net.minecraft.block.ChestBlock) copy = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                            else if (b == Blocks.BOOKSHELF || b == Blocks.GLASS || b == Blocks.COBBLESTONE || b == Blocks.STONE || b == Blocks.BRICKS || b == Blocks.STONE_BRICKS || b == Blocks.WHITE_WOOL || b == Blocks.OAK_LOG || b == Blocks.SPRUCE_LOG || b.is(net.minecraft.tags.BlockTags.PLANKS)) copy = original;
                        }
                        if (realm.getBlockState(p) != copy) realm.setBlock(p, copy, 2);
                    }
                }
            }
        }
        // Central false bed
        realm.setBlock(new BlockPos(ox, oy + 1, oz), Blocks.BLACK_WOOL.defaultBlockState(), 3);
        realm.setBlock(new BlockPos(ox, oy + 1, oz - 1), Blocks.RED_WOOL.defaultBlockState(), 3);
        // False sealed exit door
        realm.setBlock(new BlockPos(ox, oy + 1, oz + 7), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
        realm.setBlock(new BlockPos(ox, oy + 2, oz + 7), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);

        // 3 awakening resonance anchors (right-click all 3 to wake up safely)
        BlockPos[] anchors = new BlockPos[]{
                new BlockPos(ox - 5, oy + 1, oz - 3),
                new BlockPos(ox + 5, oy + 1, oz - 3),
                new BlockPos(ox, oy + 1, oz + 5)
        };
        for (BlockPos a : anchors) {
            realm.setBlock(a, Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        }
        return anchors;
    }

    @SubscribeEvent
    public static void onRightClickAnchor(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isClientSide || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || !NightmareRealmManager.isInNightmareRealm(player)) {
            return;
        }
        BlockPos clicked = event.getPos();
        if (session.activatedMask == 7 && java.util.Arrays.asList(session.anchors).contains(clicked)) {
            wakeUpSafely(player);
            event.setCanceled(true);
            return;
        }
        for (int i = 0; i < session.anchors.length; i++) {
            if (session.anchors[i].equals(clicked) && (session.activatedMask & (1 << i)) == 0) {
                session.activatedMask |= (1 << i);
                BlockState lit = Blocks.GLOWSTONE.defaultBlockState();
                event.getWorld().setBlock(clicked, lit, 3);
                event.getWorld().playSound(null, clicked.getX() + 0.5D, clicked.getY() + 0.5D, clicked.getZ() + 0.5D,
                        ModSounds.RITUAL_COMPLETE.get(), SoundCategory.PLAYERS, 1.4F, 1.1F + i * 0.1F);
                int count = Integer.bitCount(session.activatedMask);
                player.sendMessage(new TranslationTextComponent("message.theunseen.false_awakening_anchor", count)
                        .withStyle(TextFormatting.AQUA), Util.NIL_UUID);
                if (session.activatedMask == 0b111) {
                    wakeUpSafely(player);
                }
                event.setCanceled(true);
                return;
            }
        }
    }

    public static void wakeUpSafely(ServerPlayerEntity player) {
        if (player == null || player.getLevel().getServer() == null) {
            return;
        }
        MinecraftServer server = player.getLevel().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (!SESSIONS.containsKey(player.getUUID())) return;
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);
        HorrorWorldData.SavedReturnPosition ret = data.getReturnPosition(player.getUUID());
        ServerPlayerEntity moved = NightmareRealmManager.returnPlayerFromSavedPosition(server, player, ret);
        if (moved == null || NightmareRealmManager.isInNightmareRealm(moved)) return;
        player = moved;
        clearPlayer(player.getUUID());
        data.incrementFalseAwakeningCount();
        player.sendMessage(new TranslationTextComponent("message.theunseen.false_awakening_escaped")
                .withStyle(TextFormatting.GOLD, TextFormatting.ITALIC), Util.NIL_UUID);
    }
}
