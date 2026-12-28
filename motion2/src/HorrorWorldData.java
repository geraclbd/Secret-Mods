package com.theunseen.data;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.LongArrayNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HorrorWorldData extends WorldSavedData {

    public static final String DATA_NAME = "theunseen_horror_world_data";
    public static final int CURRENT_DATA_VERSION = 5;

    private int dataVersion = CURRENT_DATA_VERSION;
    private boolean curseCleared = false;
    private boolean day15Announced = false;
    private boolean pendingNightmare = false;
    private boolean parkourActive = false;
    private boolean parkourGenerated = false;

    private int lastCorruptionDay = 0;
    private int lastSignDay = 0;
    private int lastChronicleDay = 0;
    private long campaignTicks;
    private boolean migrationPending;
    private long legacyTicks;
    private boolean finalParkourCompleted;
    private transient long lastTrackedGameTime = -1L;

    // v1.1.0 progression, endings, NG+, structures, journal & anomalous weather
    private int endingUnlockedMask = 0;
    private String lastEnding = "";
    private int ngPlusCycle = 0;
    private int anomalousWeatherType = 0; // 0=none, 1=ash, 2=crimson_calm
    private int anomalousWeatherTicks = 0;
    private final java.util.Set<String> discoveredStructures = new java.util.HashSet<String>();
    private final Map<UUID, Long> journalUnlockedMask = new HashMap<UUID, Long>();
    private final Map<String, List<BlockPos>> structureMarkers = new HashMap<String, List<BlockPos>>();

    // Advanced Entity Expansion (v3 schema, backward-compatible with v1/v2)
    private boolean day21Unlocked = false;
    private boolean day21Active = false;
    private boolean day21Completed = false;
    private int falseAwakeningCount = 0;
    private UUID day21Boss;

    public UUID getDay21Boss() { return day21Boss; }
    private BlockPos bossChunk;
    public void setDay21Boss(UUID id) {
        if (!java.util.Objects.equals(id, day21Boss)) bossChunk = null;
        day21Boss = id;
        setDirty();
    }
    public void trackBoss(UUID id, BlockPos pos) {
        if (id == null || pos == null || !id.equals(day21Boss)) return;
        if (bossChunk != null && bossChunk.getX() >> 4 == pos.getX() >> 4 && bossChunk.getZ() >> 4 == pos.getZ() >> 4) return;
        bossChunk = new BlockPos(pos.getX() & ~15, 64, pos.getZ() & ~15);
        setDirty();
    }
    public BlockPos bossChunk() { return bossChunk; }
    private final Map<UUID, Long> advancedJournalMask = new HashMap<UUID, Long>();

    @Nullable
    private BlockPos parkourStartPos;
    @Nullable
    private BlockPos checkpoint1Pos;
    @Nullable
    private BlockPos checkpoint2Pos;
    @Nullable
    private BlockPos altarCenterPos;
    @Nullable
    private UUID horrorGodUuid;

    private final List<BlockPos> heartPositions = new ArrayList<BlockPos>();
    private final List<BlockPos> generatedBlocks = new ArrayList<BlockPos>();
    private final java.util.Set<UUID> arenaReturns = new java.util.HashSet<>();
    private final Map<UUID, SavedReturnPosition> returnPositions = new HashMap<UUID, SavedReturnPosition>();
    private final Map<UUID, Integer> playerCheckpoints = new HashMap<UUID, Integer>();

    public HorrorWorldData() {
        super(DATA_NAME);
    }

    public static HorrorWorldData get(ServerWorld anyWorld) {
        MinecraftServer server = anyWorld.getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        ServerWorld storageWorld = (overworld != null) ? overworld : anyWorld;
        return storageWorld.getDataStorage().computeIfAbsent(HorrorWorldData::new, DATA_NAME);
    }

    public boolean isCurseCleared() {
        return this.curseCleared;
    }

    public void setCurseCleared(boolean curseCleared) {
        this.curseCleared = curseCleared;
        this.setDirty();
    }

    public boolean isDay15Announced() {
        return this.day15Announced;
    }

    public void setDay15Announced(boolean day15Announced) {
        this.day15Announced = day15Announced;
        this.setDirty();
    }

    public boolean isPendingNightmare() {
        return this.pendingNightmare;
    }

    public void setPendingNightmare(boolean pendingNightmare) {
        this.pendingNightmare = pendingNightmare;
        this.setDirty();
    }

    public boolean isParkourActive() {
        return this.parkourActive;
    }

    public void setParkourActive(boolean parkourActive) {
        this.parkourActive = parkourActive;
        this.setDirty();
    }

    public boolean isParkourGenerated() {
        return this.parkourGenerated;
    }

    public void setParkourGenerated(boolean parkourGenerated) {
        this.parkourGenerated = parkourGenerated;
        this.setDirty();
    }

    public int getLastCorruptionDay() {
        return this.lastCorruptionDay;
    }

    public void setLastCorruptionDay(int day) {
        this.lastCorruptionDay = day;
        this.setDirty();
    }

    public int getLastSignDay() {
        return this.lastSignDay;
    }

    public void setLastSignDay(int day) {
        this.lastSignDay = day;
        this.setDirty();
    }

    public int getLastChronicleDay() {
        return this.lastChronicleDay;
    }

    public void setLastChronicleDay(int day) {
        this.lastChronicleDay = Math.max(0, day);
        this.setDirty();
    }

    public int getDataVersion() {
        return this.dataVersion;
    }

    public int getEndingUnlockedMask() {
        return this.endingUnlockedMask;
    }

    public void unlockEnding(String endingId, int bitIndex) {
        if (bitIndex >= 0 && bitIndex < 30) {
            this.endingUnlockedMask |= (1 << bitIndex);
        }
        this.lastEnding = (endingId != null) ? endingId : "";
        this.setDirty();
    }

    public boolean isDay21Unlocked() {
        return this.day21Unlocked;
    }

    public void setDay21Unlocked(boolean unlocked) {
        this.day21Unlocked = unlocked;
        this.setDirty();
    }

    public boolean isDay21Active() {
        return this.day21Active;
    }

    public void setDay21Active(boolean active) {
        this.day21Active = active;
        if (!active) setDay21Boss(null);
        this.setDirty();
    }

    public boolean isDay21Completed() {
        return this.day21Completed;
    }

    public void setDay21Completed(boolean completed) {
        this.day21Completed = completed;
        this.setDirty();
    }

    public int getFalseAwakeningCount() {
        return this.falseAwakeningCount;
    }

    public void incrementFalseAwakeningCount() {
        this.falseAwakeningCount = Math.min(999, this.falseAwakeningCount + 1);
        this.setDirty();
    }

    public long getAdvancedJournalMask(UUID playerId) {
        if (playerId == null) {
            return 0L;
        }
        Long val = this.advancedJournalMask.get(playerId);
        return (val != null) ? val : 0L;
    }

    public boolean unlockAdvancedJournalBit(UUID playerId, int bit) {
        if (playerId == null || bit < 0 || bit >= 62) {
            return false;
        }
        long current = getAdvancedJournalMask(playerId);
        long next = current | (1L << bit);
        if (next != current) {
            this.advancedJournalMask.put(playerId, next);
            this.setDirty();
            return true;
        }
        return false;
    }

    public String getLastEnding() {
        return (this.lastEnding != null) ? this.lastEnding : "";
    }

    public int getNgPlusCycle() {
        return Math.max(0, this.ngPlusCycle);
    }

    public void incrementNgPlusCycle() {
        this.ngPlusCycle = Math.min(99, this.ngPlusCycle + 1);
        this.setDirty();
    }

    public int getAnomalousWeatherType() {
        return this.anomalousWeatherType;
    }

    public int getAnomalousWeatherTicks() {
        return this.anomalousWeatherTicks;
    }

    public void setAnomalousWeather(int type, int ticks) {
        this.anomalousWeatherType = Math.max(0, Math.min(2, type));
        this.anomalousWeatherTicks = Math.max(0, Math.min(24000, ticks));
        this.setDirty();
    }

    public boolean tickAnomalousWeather() {
        if (this.anomalousWeatherTicks > 0) {
            this.anomalousWeatherTicks--;
            if (this.anomalousWeatherTicks == 0) {
                this.anomalousWeatherType = 0;
                this.setDirty();
                return true;
            }
        }
        return false;
    }

    public boolean markStructureDiscovered(String structureId) {
        if (structureId == null || structureId.isEmpty() || this.discoveredStructures.size() >= 64) {
            return false;
        }
        boolean added = this.discoveredStructures.add(structureId);
        if (added) {
            this.setDirty();
        }
        return added;
    }

    public java.util.Set<String> getDiscoveredStructures() {
        return Collections.unmodifiableSet(this.discoveredStructures);
    }

    public void recordStructureMarker(String structureId, BlockPos pos) {
        if (structureId == null || pos == null) {
            return;
        }
        List<BlockPos> list = this.structureMarkers.computeIfAbsent(structureId, k -> new ArrayList<BlockPos>());
        if (list.size() < 24) {
            list.add(pos.immutable());
            this.setDirty();
        }
    }

    public Map<String, List<BlockPos>> getStructureMarkers() {
        return this.structureMarkers;
    }

    public long getJournalMask(UUID playerId) {
        if (playerId == null) {
            return 0L;
        }
        Long val = this.journalUnlockedMask.get(playerId);
        return (val != null) ? val : 0L;
    }

    public boolean unlockJournalBit(UUID playerId, int bit) {
        if (playerId == null || bit < 0 || bit >= 62) {
            return false;
        }
        long current = getJournalMask(playerId);
        long next = current | (1L << bit);
        if (next == current) {
            return false;
        }
        this.journalUnlockedMask.put(playerId, next);
        this.setDirty();
        return true;
    }

    public void setJournalMask(UUID playerId, long mask) {
        if (playerId != null) {
            this.journalUnlockedMask.put(playerId, mask);
            this.setDirty();
        }
    }

    public void advanceProgressionTime(long gameTime, boolean running) {
        boolean enabled = running && !migrationPending && !curseCleared && !parkourActive
                && !day21Active && !day21Completed && !finalParkourCompleted;
        long next = CampaignRules.advance(campaignTicks, lastTrackedGameTime, gameTime, enabled);
        lastTrackedGameTime = gameTime;
        if (next != campaignTicks) {
            campaignTicks = next;
            setDirty();
        }
    }

    /** Motion2 compatibility. Gameplay ticks are routed through CampaignHooks.tick. */
    public long getEffectiveProgressionTicks(long ignoredDaylight) { return campaignTicks; }
    public void advanceProgressionTime(long ignoredDaylight,long gameTime) { advanceProgressionTime(gameTime,true); }

    public long getEffectiveProgressionTicks() { return campaignTicks; }
    public boolean needsCampaignReview() { return migrationPending; }
    public long getLegacyTicks() { return legacyTicks; }

    public void forceProgressionDayTime(long ticks) {
        campaignTicks = CampaignRules.clamp(ticks);
        migrationPending = false;
        lastTrackedGameTime = -1L;
        setDirty();
    }

    public boolean canReawaken() {
        return curseCleared && !parkourActive && !day21Active && !day21Completed && !day21Unlocked;
    }
    /** Shift-use the Eye after an ordinary ending. Keep the current NG+ cycle and journals. */
    public void reawaken(boolean ignored) {
        if (!canReawaken()) return;
        curseCleared = false;
        day15Announced = pendingNightmare = finalParkourCompleted = false;
        lastChronicleDay = lastSignDay = lastCorruptionDay = 0;
        horrorGodUuid = null;
        forceProgressionDayTime(0L);
    }

    public boolean isFinalParkourCompleted() { return finalParkourCompleted; }

    public boolean shouldRestoreArena() {
        return parkourActive && !finalParkourCompleted && !curseCleared && !day21Active && !day21Completed;
    }

    public boolean canStartFinalParkour() {
        return !migrationPending && !parkourActive && !finalParkourCompleted && !curseCleared
                && !day21Active && !day21Completed && !day21Unlocked;
    }

    public boolean canStartSecret(boolean force) {
        return !migrationPending && !parkourActive && !day21Active && !day21Completed
                && (force || curseCleared);
    }

    public boolean claimParkourVictory(UUID defeated) {
        if (!parkourActive || finalParkourCompleted || day21Active || day21Completed
                || defeated == null || !defeated.equals(horrorGodUuid)) return false;
        finalParkourCompleted = true;
        setDirty();
        return true;
    }

    public boolean claimSecretVictory(UUID defeated) {
        if (!day21Active || day21Completed || parkourActive || defeated == null
                || !defeated.equals(day21Boss)) return false;
        setDay21Active(false);
        day21Completed = true;
        curseCleared = true;
        return true;
    }

    @Nullable
    public BlockPos getParkourStartPos() {
        return this.parkourStartPos;
    }

    public void setParkourStartPos(@Nullable BlockPos pos) {
        this.parkourStartPos = (pos != null) ? pos.immutable() : null;
        this.setDirty();
    }

    @Nullable
    public BlockPos getCheckpoint1Pos() {
        return this.checkpoint1Pos;
    }

    public void setCheckpoint1Pos(@Nullable BlockPos pos) {
        this.checkpoint1Pos = (pos != null) ? pos.immutable() : null;
        this.setDirty();
    }

    @Nullable
    public BlockPos getCheckpoint2Pos() {
        return this.checkpoint2Pos;
    }

    public void setCheckpoint2Pos(@Nullable BlockPos pos) {
        this.checkpoint2Pos = (pos != null) ? pos.immutable() : null;
        this.setDirty();
    }

    @Nullable
    public BlockPos getAltarCenterPos() {
        return this.altarCenterPos;
    }

    public void setAltarCenterPos(@Nullable BlockPos pos) {
        this.altarCenterPos = (pos != null) ? pos.immutable() : null;
        this.setDirty();
    }

    @Nullable
    public UUID getHorrorGodUuid() {
        return this.horrorGodUuid;
    }

    public void setHorrorGodUuid(@Nullable UUID uuid) {
        this.horrorGodUuid = uuid;
        this.setDirty();
    }

    public List<BlockPos> getHeartPositions() {
        return Collections.unmodifiableList(this.heartPositions);
    }

    public void setHeartPositions(List<BlockPos> hearts) {
        this.heartPositions.clear();
        for (BlockPos pos : hearts) {
            this.heartPositions.add(pos.immutable());
        }
        this.setDirty();
    }

    public boolean isHeartPosition(BlockPos pos) {
        return this.heartPositions.contains(pos);
    }

    public boolean removeHeartPosition(BlockPos pos) {
        boolean removed = this.heartPositions.remove(pos);
        if (removed) {
            this.setDirty();
        }
        return removed;
    }

    public int getRemainingHeartsCount() {
        return this.heartPositions.size();
    }

    public List<BlockPos> getGeneratedBlocks() {
        return Collections.unmodifiableList(this.generatedBlocks);
    }

    public void setGeneratedBlocks(List<BlockPos> blocks) {
        this.generatedBlocks.clear();
        for (BlockPos pos : blocks) {
            this.generatedBlocks.add(pos.immutable());
        }
        this.setDirty();
    }

    public void clearGeneratedBlocks() {
        this.generatedBlocks.clear();
        this.heartPositions.clear();
        this.parkourStartPos = null;
        this.checkpoint1Pos = null;
        this.checkpoint2Pos = null;
        this.altarCenterPos = null;
        this.horrorGodUuid = null;
        this.parkourGenerated = false;
        this.playerCheckpoints.clear();
        this.setDirty();
    }

    public void saveReturnPosition(UUID playerId, RegistryKey<World> dimension,
                                   double x, double y, double z, float yaw, float pitch) {
        if (playerId == null || dimension == null) {
            return;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            return;
        }
        float clampedPitch = Math.max(-89.9F, Math.min(89.9F, pitch));
        this.returnPositions.put(playerId, new SavedReturnPosition(dimension, x, y, z, yaw, clampedPitch));
        if (parkourActive) arenaReturns.add(playerId);
        else arenaReturns.remove(playerId);
        this.setDirty();
    }

    @Nullable
    public SavedReturnPosition getReturnPosition(UUID playerId) {
        return this.returnPositions.get(playerId);
    }

    public void markArenaReturn(UUID player) {
        if (returnPositions.containsKey(player) && arenaReturns.add(player)) setDirty();
    }

    public boolean hasArenaReturn(UUID player) {
        return arenaReturns.contains(player) && returnPositions.containsKey(player);
    }

    public void clearReturnPositions() {
        arenaReturns.clear();
        this.returnPositions.clear();
        this.setDirty();
    }

    public void removeReturnPosition(UUID playerId) {
        if (this.returnPositions.remove(playerId) != null) {
            arenaReturns.remove(playerId);
            this.setDirty();
        }
    }

    public int getPlayerCheckpoint(UUID playerId) {
        Integer cp = this.playerCheckpoints.get(playerId);
        return (cp != null) ? cp : 0;
    }

    public void setPlayerCheckpoint(UUID playerId, int checkpointIndex) {
        this.playerCheckpoints.put(playerId, checkpointIndex);
        this.setDirty();
    }

    public BlockPos getRespawnPosForPlayer(UUID playerId) {
        int cp = this.getPlayerCheckpoint(playerId);
        if (cp >= 2 && this.checkpoint2Pos != null) {
            return this.checkpoint2Pos;
        }
        if (cp >= 1 && this.checkpoint1Pos != null) {
            return this.checkpoint1Pos;
        }
        return this.parkourStartPos;
    }

    public void resetAll() {
        setDay21Boss(null);
        this.day21Unlocked = this.day21Active = this.day21Completed = false;
        this.falseAwakeningCount = 0;
        this.curseCleared = false;
        this.day15Announced = false;
        this.pendingNightmare = false;
        this.parkourActive = false;
        this.parkourGenerated = false;
        this.lastCorruptionDay = 0;
        this.lastSignDay = 0;
        this.lastChronicleDay = 0;
        this.campaignTicks = this.legacyTicks = 0L;
        this.migrationPending = this.finalParkourCompleted = false;
        this.lastTrackedGameTime = -1L;
        this.parkourStartPos = null;
        this.checkpoint1Pos = null;
        this.checkpoint2Pos = null;
        this.altarCenterPos = null;
        this.horrorGodUuid = null;
        this.heartPositions.clear();
        this.generatedBlocks.clear();
        // Offline players may still need their return position after NG+ or reset.
        this.playerCheckpoints.clear();
        this.anomalousWeatherType = 0;
        this.anomalousWeatherTicks = 0;
        this.setDirty();
    }

    public void resetForNewGamePlus() {
        setDay21Boss(null);
        this.day21Unlocked = this.day21Active = this.day21Completed = false;
        this.curseCleared = false;
        this.day15Announced = false;
        this.pendingNightmare = false;
        this.parkourActive = false;
        this.parkourGenerated = false;
        this.lastCorruptionDay = 0;
        this.lastSignDay = 0;
        this.lastChronicleDay = 0;
        this.campaignTicks = this.legacyTicks = 0L;
        this.migrationPending = this.finalParkourCompleted = false;
        this.lastTrackedGameTime = -1L;
        this.anomalousWeatherType = 0;
        this.anomalousWeatherTicks = 0;
        this.parkourStartPos = null;
        this.checkpoint1Pos = null;
        this.checkpoint2Pos = null;
        this.altarCenterPos = null;
        this.horrorGodUuid = null;
        this.heartPositions.clear();
        this.generatedBlocks.clear();
        // Offline players may still need their return position after NG+ or reset.
        this.playerCheckpoints.clear();
        this.incrementNgPlusCycle();
    }

    @Override
    public void load(CompoundNBT nbt) {
        this.dataVersion = nbt.contains("DataVersion", Constants.NBT.TAG_ANY_NUMERIC) ? nbt.getInt("DataVersion") : 1;
        this.curseCleared = nbt.contains("CurseCleared", Constants.NBT.TAG_ANY_NUMERIC) && nbt.getBoolean("CurseCleared");
        this.day15Announced = nbt.contains("Day15Announced", Constants.NBT.TAG_ANY_NUMERIC) && nbt.getBoolean("Day15Announced");
        this.pendingNightmare = nbt.contains("PendingNightmare", Constants.NBT.TAG_ANY_NUMERIC) && nbt.getBoolean("PendingNightmare");
        this.parkourActive = nbt.contains("ParkourActive", Constants.NBT.TAG_ANY_NUMERIC) && nbt.getBoolean("ParkourActive");
        this.parkourGenerated = nbt.contains("ParkourGenerated", Constants.NBT.TAG_ANY_NUMERIC) && nbt.getBoolean("ParkourGenerated");
        this.lastCorruptionDay = nbt.contains("LastCorruptionDay", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, nbt.getInt("LastCorruptionDay")) : 0;
        this.lastSignDay = nbt.contains("LastSignDay", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, nbt.getInt("LastSignDay")) : 0;
        this.lastChronicleDay = nbt.contains("LastChronicleDay", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, nbt.getInt("LastChronicleDay")) : 0;
        this.lastTrackedGameTime = -1L;
        this.finalParkourCompleted = nbt.getBoolean("FinalParkourCompleted");

        this.parkourStartPos = nbt.contains("ParkourStart", Constants.NBT.TAG_COMPOUND) ? NBTUtil.readBlockPos(nbt.getCompound("ParkourStart")) : null;
        this.checkpoint1Pos = nbt.contains("Checkpoint1", Constants.NBT.TAG_COMPOUND) ? NBTUtil.readBlockPos(nbt.getCompound("Checkpoint1")) : null;
        this.checkpoint2Pos = nbt.contains("Checkpoint2", Constants.NBT.TAG_COMPOUND) ? NBTUtil.readBlockPos(nbt.getCompound("Checkpoint2")) : null;
        this.altarCenterPos = nbt.contains("AltarCenter", Constants.NBT.TAG_COMPOUND) ? NBTUtil.readBlockPos(nbt.getCompound("AltarCenter")) : null;
        this.horrorGodUuid = nbt.hasUUID("HorrorGodUuid") ? nbt.getUUID("HorrorGodUuid") : null;

        this.heartPositions.clear();
        if (nbt.contains("Hearts", Constants.NBT.TAG_LONG_ARRAY)) {
            long[] packed = nbt.getLongArray("Hearts");
            for (long val : packed) {
                this.heartPositions.add(BlockPos.of(val));
            }
        }

        this.generatedBlocks.clear();
        if (nbt.contains("GeneratedBlocks", Constants.NBT.TAG_LONG_ARRAY)) {
            long[] packed = nbt.getLongArray("GeneratedBlocks");
            for (long val : packed) {
                this.generatedBlocks.add(BlockPos.of(val));
            }
        }

        arenaReturns.clear();
        this.returnPositions.clear();
        if (nbt.contains("ReturnPositions", Constants.NBT.TAG_LIST)) {
            ListNBT returnList = nbt.getList("ReturnPositions", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < returnList.size(); i++) {
                CompoundNBT entry = returnList.getCompound(i);
                if (!entry.hasUUID("PlayerId")) {
                    continue;
                }
                UUID playerId = entry.getUUID("PlayerId");
                ResourceLocation dimId = entry.contains("Dimension", Constants.NBT.TAG_STRING)
                        ? ResourceLocation.tryParse(entry.getString("Dimension"))
                        : null;
                RegistryKey<World> dimKey = (dimId != null)
                        ? RegistryKey.create(Registry.DIMENSION_REGISTRY, dimId)
                        : World.OVERWORLD;
                double rx = entry.contains("X", Constants.NBT.TAG_ANY_NUMERIC) ? entry.getDouble("X") : 0.5D;
                double ry = entry.contains("Y", Constants.NBT.TAG_ANY_NUMERIC) ? entry.getDouble("Y") : 64.0D;
                double rz = entry.contains("Z", Constants.NBT.TAG_ANY_NUMERIC) ? entry.getDouble("Z") : 0.5D;
                float ryaw = entry.contains("Yaw", Constants.NBT.TAG_ANY_NUMERIC) ? entry.getFloat("Yaw") : 0.0F;
                float rpitch = entry.contains("Pitch", Constants.NBT.TAG_ANY_NUMERIC) ? entry.getFloat("Pitch") : 0.0F;
                if (!Double.isFinite(rx) || !Double.isFinite(ry) || !Double.isFinite(rz)
                        || !Float.isFinite(ryaw) || !Float.isFinite(rpitch)) {
                    continue;
                }
                rpitch = Math.max(-89.9F, Math.min(89.9F, rpitch));
                this.returnPositions.put(playerId, new SavedReturnPosition(dimKey, rx, ry, rz, ryaw, rpitch));
                if (entry.getBoolean("ArenaReturn") || (parkourActive && !entry.contains("ArenaReturn"))) {
                    arenaReturns.add(playerId);
                }
            }
        }

        this.playerCheckpoints.clear();
        if (nbt.contains("PlayerCheckpoints", Constants.NBT.TAG_LIST)) {
            ListNBT cpList = nbt.getList("PlayerCheckpoints", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < cpList.size(); i++) {
                CompoundNBT entry = cpList.getCompound(i);
                if (entry.hasUUID("PlayerId") && entry.contains("Checkpoint", Constants.NBT.TAG_ANY_NUMERIC)) {
                    this.playerCheckpoints.put(entry.getUUID("PlayerId"), Math.max(0, entry.getInt("Checkpoint")));
                }
            }
        }

        // v1.1.0 fields (safe defaults for seamless 1.0.1 -> 1.1.0 migration)
        this.endingUnlockedMask = nbt.contains("EndingUnlockedMask", Constants.NBT.TAG_ANY_NUMERIC) ? nbt.getInt("EndingUnlockedMask") : 0;
        this.lastEnding = nbt.contains("LastEnding", Constants.NBT.TAG_STRING) ? nbt.getString("LastEnding") : "";
        this.ngPlusCycle = nbt.contains("NgPlusCycle", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, Math.min(99, nbt.getInt("NgPlusCycle"))) : 0;
        this.anomalousWeatherType = nbt.contains("WeatherAnomalyType", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, Math.min(2, nbt.getInt("WeatherAnomalyType"))) : 0;
        this.anomalousWeatherTicks = nbt.contains("WeatherAnomalyTicks", Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, Math.min(24000, nbt.getInt("WeatherAnomalyTicks"))) : 0;

        this.discoveredStructures.clear();
        if (nbt.contains("DiscoveredStructures", Constants.NBT.TAG_LIST)) {
            ListNBT ds = nbt.getList("DiscoveredStructures", Constants.NBT.TAG_STRING);
            for (int i = 0; i < ds.size() && this.discoveredStructures.size() < 64; i++) {
                String s = ds.getString(i);
                if (s != null && !s.isEmpty()) {
                    this.discoveredStructures.add(s);
                }
            }
        }

        this.journalUnlockedMask.clear();
        if (nbt.contains("JournalMasks", Constants.NBT.TAG_LIST)) {
            ListNBT jm = nbt.getList("JournalMasks", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < jm.size(); i++) {
                CompoundNBT entry = jm.getCompound(i);
                if (entry.hasUUID("PlayerId") && entry.contains("Mask", Constants.NBT.TAG_ANY_NUMERIC)) {
                    this.journalUnlockedMask.put(entry.getUUID("PlayerId"), entry.getLong("Mask"));
                }
            }
        }

        this.structureMarkers.clear();
        if (nbt.contains("StructureMarkers", Constants.NBT.TAG_LIST)) {
            ListNBT sm = nbt.getList("StructureMarkers", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < sm.size(); i++) {
                CompoundNBT entry = sm.getCompound(i);
                if (entry.contains("Id", Constants.NBT.TAG_STRING) && entry.contains("Positions", Constants.NBT.TAG_LONG_ARRAY)) {
                    String id = entry.getString("Id");
                    long[] arr = entry.getLongArray("Positions");
                    List<BlockPos> list = new ArrayList<BlockPos>();
                    for (int j = 0; j < arr.length && j < 24; j++) {
                        list.add(BlockPos.of(arr[j]));
                    }
                    if (!id.isEmpty() && !list.isEmpty()) {
                        this.structureMarkers.put(id, list);
                    }
                }
            }
        }

        // Seamless migration flag upgrade from 1.0.1 (v1) / 1.1.0 (v2) to v3
        this.day21Unlocked = nbt.contains("Day21Unlocked") && nbt.getBoolean("Day21Unlocked");
        day21Boss = nbt.hasUUID("Day21Boss") ? nbt.getUUID("Day21Boss") : null;
        bossChunk = day21Boss != null && nbt.contains("NF21Chunk", 4) ? BlockPos.of(nbt.getLong("NF21Chunk")) : null;
        this.day21Active = nbt.contains("Day21Active") && nbt.getBoolean("Day21Active");
        this.day21Completed = nbt.contains("Day21Completed") && nbt.getBoolean("Day21Completed");
        this.falseAwakeningCount = nbt.contains("FalseAwakeningCount", Constants.NBT.TAG_ANY_NUMERIC)
                ? Math.max(0, Math.min(999, nbt.getInt("FalseAwakeningCount"))) : 0;

        this.advancedJournalMask.clear();
        if (nbt.contains("AdvancedJournalMasks", Constants.NBT.TAG_LIST)) {
            ListNBT ajm = nbt.getList("AdvancedJournalMasks", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < ajm.size(); i++) {
                CompoundNBT entry = ajm.getCompound(i);
                if (entry.hasUUID("PlayerId") && entry.contains("Mask", Constants.NBT.TAG_ANY_NUMERIC)) {
                    this.advancedJournalMask.put(entry.getUUID("PlayerId"), entry.getLong("Mask"));
                }
            }
        }

        // A contradictory legacy state must not run both arenas on re-entry.
        if ((day21Active || day21Completed || curseCleared) && parkourActive) {
            parkourActive = false;
            setDirty();
        }
        if (day21Completed) {
            day21Active = false;
            curseCleared = true;
            day21Boss = null;
            bossChunk = null;
        }
        day21Unlocked = day21Active || day21Completed || (day21Unlocked && curseCleared);
        boolean established = parkourActive || finalParkourCompleted || day21Active || day21Completed || curseCleared;
        if (nbt.contains("CampaignTicks", Constants.NBT.TAG_ANY_NUMERIC)) {
            campaignTicks = CampaignRules.clamp(nbt.getLong("CampaignTicks"));
            migrationPending = !established && nbt.getBoolean("CampaignReview");
            legacyTicks = nbt.getLong("LegacyWorldTicks");
        } else {
            legacyTicks = nbt.getLong("HighestWorldDayTime");
            boolean fast = com.theunseen.config.ModConfig.isFastMode();
            int confirmed = CampaignRules.evidence(lastChronicleDay, lastSignDay,
                    day15Announced || pendingNightmare, established);
            boolean valid = (confirmed == 0 && legacyTicks >= 0 && legacyTicks < CampaignRules.DAY)
                    || CampaignRules.consistent(legacyTicks, confirmed, fast);
            migrationPending = !established && !valid && (legacyTicks != 0L || confirmed >= 20);
            campaignTicks = valid ? CampaignRules.clamp(legacyTicks)
                    : (CampaignRules.rawDay(confirmed, fast) - 1L) * CampaignRules.DAY;
            setDirty();
        }
        if (this.dataVersion < CURRENT_DATA_VERSION) {
            this.dataVersion = CURRENT_DATA_VERSION;
            this.setDirty();
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        nbt.putInt("DataVersion", CURRENT_DATA_VERSION);
        nbt.putBoolean("CurseCleared", this.curseCleared);
        nbt.putBoolean("Day15Announced", this.day15Announced);
        nbt.putBoolean("PendingNightmare", this.pendingNightmare);
        nbt.putBoolean("ParkourActive", this.parkourActive);
        nbt.putBoolean("ParkourGenerated", this.parkourGenerated);
        nbt.putInt("LastCorruptionDay", this.lastCorruptionDay);
        nbt.putInt("LastSignDay", this.lastSignDay);
        nbt.putInt("LastChronicleDay", this.lastChronicleDay);
        nbt.putLong("CampaignTicks", campaignTicks);
        nbt.putBoolean("CampaignReview", migrationPending);
        nbt.putLong("LegacyWorldTicks", legacyTicks);
        nbt.putBoolean("FinalParkourCompleted", finalParkourCompleted);

        if (this.parkourStartPos != null) {
            nbt.put("ParkourStart", NBTUtil.writeBlockPos(this.parkourStartPos));
        }
        if (this.checkpoint1Pos != null) {
            nbt.put("Checkpoint1", NBTUtil.writeBlockPos(this.checkpoint1Pos));
        }
        if (this.checkpoint2Pos != null) {
            nbt.put("Checkpoint2", NBTUtil.writeBlockPos(this.checkpoint2Pos));
        }
        if (this.altarCenterPos != null) {
            nbt.put("AltarCenter", NBTUtil.writeBlockPos(this.altarCenterPos));
        }
        if (this.horrorGodUuid != null) {
            nbt.putUUID("HorrorGodUuid", this.horrorGodUuid);
        }

        long[] packedHearts = new long[this.heartPositions.size()];
        for (int i = 0; i < this.heartPositions.size(); i++) {
            packedHearts[i] = this.heartPositions.get(i).asLong();
        }
        nbt.put("Hearts", new LongArrayNBT(packedHearts));

        long[] packedBlocks = new long[this.generatedBlocks.size()];
        for (int i = 0; i < this.generatedBlocks.size(); i++) {
            packedBlocks[i] = this.generatedBlocks.get(i).asLong();
        }
        nbt.put("GeneratedBlocks", new LongArrayNBT(packedBlocks));

        ListNBT returnList = new ListNBT();
        for (Map.Entry<UUID, SavedReturnPosition> entry : this.returnPositions.entrySet()) {
            CompoundNBT item = new CompoundNBT();
            SavedReturnPosition pos = entry.getValue();
            item.putUUID("PlayerId", entry.getKey());
            item.putBoolean("ArenaReturn", arenaReturns.contains(entry.getKey()));
            item.putString("Dimension", pos.dimension.location().toString());
            item.putDouble("X", pos.x);
            item.putDouble("Y", pos.y);
            item.putDouble("Z", pos.z);
            item.putFloat("Yaw", pos.yaw);
            item.putFloat("Pitch", pos.pitch);
            returnList.add(item);
        }
        nbt.put("ReturnPositions", returnList);

        ListNBT cpList = new ListNBT();
        for (Map.Entry<UUID, Integer> entry : this.playerCheckpoints.entrySet()) {
            CompoundNBT item = new CompoundNBT();
            item.putUUID("PlayerId", entry.getKey());
            item.putInt("Checkpoint", entry.getValue());
            cpList.add(item);
        }
        nbt.put("PlayerCheckpoints", cpList);

        nbt.putInt("EndingUnlockedMask", this.endingUnlockedMask);
        nbt.putString("LastEnding", (this.lastEnding != null) ? this.lastEnding : "");
        nbt.putInt("NgPlusCycle", this.ngPlusCycle);
        nbt.putInt("WeatherAnomalyType", this.anomalousWeatherType);
        nbt.putInt("WeatherAnomalyTicks", this.anomalousWeatherTicks);

        ListNBT ds = new ListNBT();
        for (String id : this.discoveredStructures) {
            ds.add(net.minecraft.nbt.StringNBT.valueOf(id));
        }
        nbt.put("DiscoveredStructures", ds);

        ListNBT jm = new ListNBT();
        for (Map.Entry<UUID, Long> entry : this.journalUnlockedMask.entrySet()) {
            CompoundNBT item = new CompoundNBT();
            item.putUUID("PlayerId", entry.getKey());
            item.putLong("Mask", entry.getValue());
            jm.add(item);
        }
        nbt.put("JournalMasks", jm);

        ListNBT sm = new ListNBT();
        for (Map.Entry<String, List<BlockPos>> entry : this.structureMarkers.entrySet()) {
            CompoundNBT item = new CompoundNBT();
            item.putString("Id", entry.getKey());
            List<BlockPos> list = entry.getValue();
            long[] arr = new long[list.size()];
            for (int i = 0; i < list.size(); i++) {
                arr[i] = list.get(i).asLong();
            }
            item.put("Positions", new LongArrayNBT(arr));
            sm.add(item);
        }
        nbt.put("StructureMarkers", sm);

        nbt.putBoolean("Day21Unlocked", this.day21Unlocked);
        if (day21Boss != null) nbt.putUUID("Day21Boss", day21Boss);
        if (day21Boss != null && bossChunk != null) nbt.putLong("NF21Chunk", bossChunk.asLong());
        nbt.putBoolean("Day21Active", this.day21Active);
        nbt.putBoolean("Day21Completed", this.day21Completed);
        nbt.putInt("FalseAwakeningCount", this.falseAwakeningCount);

        ListNBT ajm = new ListNBT();
        for (Map.Entry<UUID, Long> entry : this.advancedJournalMask.entrySet()) {
            CompoundNBT item = new CompoundNBT();
            item.putUUID("PlayerId", entry.getKey());
            item.putLong("Mask", entry.getValue());
            ajm.add(item);
        }
        nbt.put("AdvancedJournalMasks", ajm);

        return nbt;
    }

    public static final class SavedReturnPosition {
        public final RegistryKey<World> dimension;
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        public SavedReturnPosition(RegistryKey<World> dimension,
                                   double x, double y, double z, float yaw, float pitch) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}
