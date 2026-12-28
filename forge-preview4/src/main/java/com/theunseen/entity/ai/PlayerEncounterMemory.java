package com.theunseen.entity.ai;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side bounded player encounter memory (UUID-only, zero Entity/Level references).
 * Persists safely to player persistent NBT and survives respawn/logout.
 * Never records microphone audio, OS data, filenames, or personal information.
 */
public final class PlayerEncounterMemory {

    public static final int MAX_ROUTE_SAMPLES = 16;

    public enum ActionType {
        WALK(0),
        CHEST_INTERACT(1),
        MINE(2),
        DOOR_USE(3),
        SNEAK(4);

        public final int id;

        ActionType(int id) {
            this.id = id;
        }

        public static ActionType fromId(int id) {
            ActionType[] vals = values();
            return (id >= 0 && id < vals.length) ? vals[id] : WALK;
        }
    }

    public static final class RouteSample {
        public final BlockPos pos;
        public final ActionType action;
        public final float yaw;

        public RouteSample(BlockPos pos, ActionType action, float yaw) {
            this.pos = pos.immutable();
            this.action = action;
            this.yaw = Float.isFinite(yaw) ? yaw : 0.0F;
        }
    }

    private static final String NBT_ROOT = "TheUnseenEncounterMemory";
    private static final String NBT_HOME = "HomePos";
    private static final String NBT_ENCOUNTERS = "Encounters";
    private static final String NBT_ROUTE = "Route";
    private static final String NBT_SPRINT_TICKS = "SprintSamples";
    private static final String NBT_CAVE_TICKS = "CaveSamples";
    private static final String NBT_INDOOR_TICKS = "IndoorSamples";
    private static final String NBT_FALSE_AWAKENINGS = "FalseAwakenings";

    private static final class MemoryEntry {
        @Nullable
        BlockPos homePos;
        final Map<String, Integer> entityEncounters = new HashMap<String, Integer>();
        final Deque<RouteSample> recentRoute = new ArrayDeque<RouteSample>(MAX_ROUTE_SAMPLES);
        int sprintSamples = 0;
        int caveSamples = 0;
        int indoorSamples = 0;
        int falseAwakenings = 0;
        int synergyCooldownTicks = 0;
        long lastRouteSampleTick = -100L;
    }

    private static final Map<UUID, MemoryEntry> MEMORIES = new ConcurrentHashMap<UUID, MemoryEntry>();

    private PlayerEncounterMemory() {
    }

    private static MemoryEntry getOrLoad(ServerPlayerEntity player) {
        UUID id = player.getUUID();
        MemoryEntry entry = MEMORIES.get(id);
        if (entry == null) {
            entry = new MemoryEntry();
            loadFromNbt(entry, player.getPersistentData());
            MEMORIES.put(id, entry);
        }
        return entry;
    }

    public static void savePlayer(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        MemoryEntry entry = MEMORIES.get(player.getUUID());
        if (entry != null) {
            saveToNbt(entry, player.getPersistentData());
        }
    }

    public static void copyOnClone(ServerPlayerEntity original, ServerPlayerEntity cloned) {
        if (original == null || cloned == null) {
            return;
        }
        savePlayer(original);
        if (original.getPersistentData().contains(NBT_ROOT, Constants.NBT.TAG_COMPOUND)) {
            cloned.getPersistentData().put(NBT_ROOT, original.getPersistentData().getCompound(NBT_ROOT).copy());
        }
        MEMORIES.remove(original.getUUID());
    }

    public static void removePlayer(@Nullable UUID playerId) {
        if (playerId != null) {
            MEMORIES.remove(playerId);
        }
    }

    public static void clearAll() {
        MEMORIES.clear();
    }

    public static void rememberHome(ServerPlayerEntity player, BlockPos pos) {
        if (player == null || pos == null) {
            return;
        }
        MemoryEntry entry = getOrLoad(player);
        entry.homePos = pos.immutable();
        saveToNbt(entry, player.getPersistentData());
    }

    @Nullable
    public static BlockPos getHomePos(ServerPlayerEntity player) {
        if (player == null) {
            return null;
        }
        return getOrLoad(player).homePos;
    }

    public static int getEncounterCount(ServerPlayerEntity player, String entityId) {
        if (player == null || entityId == null) {
            return 0;
        }
        Integer count = getOrLoad(player).entityEncounters.get(entityId);
        return (count != null) ? count.intValue() : 0;
    }

    public static int incrementEncounter(ServerPlayerEntity player, String entityId) {
        if (player == null || entityId == null) {
            return 0;
        }
        MemoryEntry entry = getOrLoad(player);
        int next = Math.min(999, entry.entityEncounters.getOrDefault(entityId, 0) + 1);
        entry.entityEncounters.put(entityId, next);
        saveToNbt(entry, player.getPersistentData());
        return next;
    }

    public static int getFalseAwakenings(ServerPlayerEntity player) {
        if (player == null) {
            return 0;
        }
        return getOrLoad(player).falseAwakenings;
    }

    public static void incrementFalseAwakening(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        MemoryEntry entry = getOrLoad(player);
        entry.falseAwakenings = Math.min(999, entry.falseAwakenings + 1);
        saveToNbt(entry, player.getPersistentData());
    }

    public static void recordAction(ServerPlayerEntity player, BlockPos pos, ActionType action) {
        if (player == null || pos == null || action == null) {
            return;
        }
        MemoryEntry entry = getOrLoad(player);
        long now = player.level.getGameTime();
        if (action == ActionType.WALK && (now - entry.lastRouteSampleTick) < 30L) {
            return;
        }
        entry.lastRouteSampleTick = now;
        while (entry.recentRoute.size() >= MAX_ROUTE_SAMPLES) {
            entry.recentRoute.pollFirst();
        }
        entry.recentRoute.addLast(new RouteSample(pos, action, player.yRot));
    }

    public static List<RouteSample> snapshotRoute(ServerPlayerEntity player) {
        if (player == null) {
            return new ArrayList<RouteSample>(0);
        }
        return new ArrayList<RouteSample>(getOrLoad(player).recentRoute);
    }

    public static void recordHabitTick(ServerPlayerEntity player, boolean sprinting, boolean inCave, boolean indoors) {
        if (player == null) {
            return;
        }
        MemoryEntry entry = getOrLoad(player);
        if (sprinting) {
            entry.sprintSamples = Math.min(10000, entry.sprintSamples + 1);
        }
        if (inCave) {
            entry.caveSamples = Math.min(10000, entry.caveSamples + 1);
        }
        if (indoors) {
            entry.indoorSamples = Math.min(10000, entry.indoorSamples + 1);
        }
        if (entry.synergyCooldownTicks > 0) {
            entry.synergyCooldownTicks--;
        }
    }

    public static int getSprintSamples(ServerPlayerEntity player) {
        return (player == null) ? 0 : getOrLoad(player).sprintSamples;
    }

    public static int getCaveSamples(ServerPlayerEntity player) {
        return (player == null) ? 0 : getOrLoad(player).caveSamples;
    }

    public static int getIndoorSamples(ServerPlayerEntity player) {
        return (player == null) ? 0 : getOrLoad(player).indoorSamples;
    }

    public static boolean canTriggerSynergy(ServerPlayerEntity player) {
        return player != null && getOrLoad(player).synergyCooldownTicks <= 0;
    }

    public static void setSynergyCooldown(ServerPlayerEntity player, int ticks) {
        if (player != null) {
            getOrLoad(player).synergyCooldownTicks = Math.max(0, Math.min(20 * 600, ticks));
        }
    }

    private static void saveToNbt(MemoryEntry entry, CompoundNBT playerRoot) {
        CompoundNBT tag = new CompoundNBT();
        if (entry.homePos != null) {
            tag.put(NBT_HOME, NBTUtil.writeBlockPos(entry.homePos));
        }
        CompoundNBT enc = new CompoundNBT();
        for (Map.Entry<String, Integer> e : entry.entityEncounters.entrySet()) {
            enc.putInt(e.getKey(), e.getValue());
        }
        tag.put(NBT_ENCOUNTERS, enc);

        ListNBT routeList = new ListNBT();
        for (RouteSample s : entry.recentRoute) {
            CompoundNBT st = new CompoundNBT();
            st.putInt("X", s.pos.getX());
            st.putInt("Y", s.pos.getY());
            st.putInt("Z", s.pos.getZ());
            st.putByte("A", (byte) s.action.id);
            st.putFloat("Yaw", s.yaw);
            routeList.add(st);
        }
        tag.put(NBT_ROUTE, routeList);
        tag.putInt(NBT_SPRINT_TICKS, entry.sprintSamples);
        tag.putInt(NBT_CAVE_TICKS, entry.caveSamples);
        tag.putInt(NBT_INDOOR_TICKS, entry.indoorSamples);
        tag.putInt(NBT_FALSE_AWAKENINGS, entry.falseAwakenings);
        playerRoot.put(NBT_ROOT, tag);
    }

    private static void loadFromNbt(MemoryEntry entry, CompoundNBT playerRoot) {
        if (!playerRoot.contains(NBT_ROOT, Constants.NBT.TAG_COMPOUND)) {
            return;
        }
        CompoundNBT tag = playerRoot.getCompound(NBT_ROOT);
        if (tag.contains(NBT_HOME, Constants.NBT.TAG_COMPOUND)) {
            entry.homePos = NBTUtil.readBlockPos(tag.getCompound(NBT_HOME));
        }
        entry.entityEncounters.clear();
        if (tag.contains(NBT_ENCOUNTERS, Constants.NBT.TAG_COMPOUND)) {
            CompoundNBT enc = tag.getCompound(NBT_ENCOUNTERS);
            for (String k : enc.getAllKeys()) {
                entry.entityEncounters.put(k, Math.max(0, Math.min(999, enc.getInt(k))));
            }
        }
        entry.recentRoute.clear();
        if (tag.contains(NBT_ROUTE, Constants.NBT.TAG_LIST)) {
            ListNBT list = tag.getList(NBT_ROUTE, Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.size() && entry.recentRoute.size() < MAX_ROUTE_SAMPLES; i++) {
                CompoundNBT st = list.getCompound(i);
                entry.recentRoute.addLast(new RouteSample(
                        new BlockPos(st.getInt("X"), st.getInt("Y"), st.getInt("Z")),
                        ActionType.fromId(st.getByte("A")),
                        st.getFloat("Yaw")
                ));
            }
        }
        entry.sprintSamples = Math.max(0, tag.getInt(NBT_SPRINT_TICKS));
        entry.caveSamples = Math.max(0, tag.getInt(NBT_CAVE_TICKS));
        entry.indoorSamples = Math.max(0, tag.getInt(NBT_INDOOR_TICKS));
        entry.falseAwakenings = Math.max(0, tag.getInt(NBT_FALSE_AWAKENINGS));
    }
}
