package com.theunseen.init;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.theunseen.TheUnseenMod;
import net.minecraft.resources.IResource;
import net.minecraft.resources.IResourceManager;
import net.minecraft.resources.IResourceManagerReloadListener;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Серверо-безопасный 1.16.5-нативный список разрешённых биомов для спавна ужасов.
 * - Не использует несовместимый с 1.16.5 путь tags/worldgen/biome/*.
 * - Включает встроенный DEFAULT_ALLOWED_BIOMES (57 ванильных Overworld-биомов 1.16.5),
 *   чтобы BiomeLoadingEvent работал детерминированно ещё до завершения AddReloadListenerEvent.
 * - Поддерживает опциональный датапак-оверрайд {@code data/theunseen/spawn_biomes.json}.
 */
public final class ModBiomeTags {

    private static final ResourceLocation SPAWN_BIOMES_OVERRIDE =
            new ResourceLocation(TheUnseenMod.MOD_ID, "spawn_biomes.json");
    private static final ResourceLocation THE_VOID = new ResourceLocation("minecraft", "the_void");
    private static final Gson GSON = new Gson();

    private static final Set<ResourceLocation> DEFAULT_ALLOWED_BIOMES;

    static {
        List<String> ids = Arrays.asList(
                "minecraft:plains",
                "minecraft:sunflower_plains",
                "minecraft:desert",
                "minecraft:desert_hills",
                "minecraft:desert_lakes",
                "minecraft:mountains",
                "minecraft:gravelly_mountains",
                "minecraft:wooded_mountains",
                "minecraft:modified_gravelly_mountains",
                "minecraft:mountain_edge",
                "minecraft:forest",
                "minecraft:wooded_hills",
                "minecraft:flower_forest",
                "minecraft:birch_forest",
                "minecraft:birch_forest_hills",
                "minecraft:tall_birch_forest",
                "minecraft:tall_birch_hills",
                "minecraft:dark_forest",
                "minecraft:dark_forest_hills",
                "minecraft:taiga",
                "minecraft:taiga_hills",
                "minecraft:taiga_mountains",
                "minecraft:giant_tree_taiga",
                "minecraft:giant_tree_taiga_hills",
                "minecraft:giant_spruce_taiga",
                "minecraft:giant_spruce_taiga_hills",
                "minecraft:snowy_taiga",
                "minecraft:snowy_taiga_hills",
                "minecraft:snowy_taiga_mountains",
                "minecraft:snowy_tundra",
                "minecraft:snowy_mountains",
                "minecraft:ice_spikes",
                "minecraft:swamp",
                "minecraft:swamp_hills",
                "minecraft:jungle",
                "minecraft:jungle_hills",
                "minecraft:jungle_edge",
                "minecraft:modified_jungle",
                "minecraft:modified_jungle_edge",
                "minecraft:bamboo_jungle",
                "minecraft:bamboo_jungle_hills",
                "minecraft:savanna",
                "minecraft:savanna_plateau",
                "minecraft:shattered_savanna",
                "minecraft:shattered_savanna_plateau",
                "minecraft:badlands",
                "minecraft:badlands_plateau",
                "minecraft:wooded_badlands_plateau",
                "minecraft:modified_badlands_plateau",
                "minecraft:modified_wooded_badlands_plateau",
                "minecraft:eroded_badlands",
                "minecraft:river",
                "minecraft:frozen_river",
                "minecraft:beach",
                "minecraft:snowy_beach",
                "minecraft:stone_shore"
        );
        Set<ResourceLocation> defaults = new HashSet<ResourceLocation>();
        for (String id : ids) {
            ResourceLocation loc = ResourceLocation.tryParse(id);
            if (loc != null) {
                defaults.add(loc);
            }
        }
        DEFAULT_ALLOWED_BIOMES = Collections.unmodifiableSet(defaults);
    }

    private static volatile Set<ResourceLocation> ALLOWED_BIOMES = Collections.emptySet();
    private static volatile boolean overrideLoaded = false;

    private ModBiomeTags() {
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener((IResourceManagerReloadListener) ModBiomeTags::reloadFromResourceManager);
    }

    private static void reloadFromResourceManager(IResourceManager resourceManager) {
        Set<ResourceLocation> loaded = new HashSet<ResourceLocation>(DEFAULT_ALLOWED_BIOMES);
        boolean foundAny = false;
        try {
            if (resourceManager.hasResource(SPAWN_BIOMES_OVERRIDE)) {
                List<IResource> resources = resourceManager.getResources(SPAWN_BIOMES_OVERRIDE);
                for (IResource resource : resources) {
                    try (Reader reader = new BufferedReader(
                            new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                        JsonObject json = JSONUtils.fromJson(GSON, reader, JsonObject.class);
                        if (json == null) {
                            continue;
                        }
                        foundAny = true;
                        if (JSONUtils.getAsBoolean(json, "replace", false)) {
                            loaded.clear();
                        }
                        if (json.has("values") && json.get("values").isJsonArray()) {
                            JsonArray values = json.getAsJsonArray("values");
                            for (JsonElement element : values) {
                                String rawId = null;
                                if (element.isJsonPrimitive()) {
                                    rawId = element.getAsString();
                                } else if (element.isJsonObject()) {
                                    rawId = JSONUtils.getAsString(element.getAsJsonObject(), "id", null);
                                }
                                if (rawId != null && !rawId.isEmpty() && !rawId.startsWith("#")) {
                                    ResourceLocation loc = ResourceLocation.tryParse(rawId);
                                    if (loc != null) {
                                        loaded.add(loc);
                                    }
                                }
                            }
                        }
                    } finally {
                        resource.close();
                    }
                }
            }
        } catch (Exception e) {
            TheUnseenMod.LOGGER.error("Failed to reload biome override {}", SPAWN_BIOMES_OVERRIDE, e);
        }

        if (foundAny) {
            ALLOWED_BIOMES = Collections.unmodifiableSet(loaded);
            overrideLoaded = true;
            TheUnseenMod.LOGGER.debug("Loaded biome override {} ({} allowed biomes).", SPAWN_BIOMES_OVERRIDE, loaded.size());
        } else {
            ALLOWED_BIOMES = Collections.emptySet();
            overrideLoaded = false;
        }
    }

    public static boolean canSpawnHorrors(@Nullable ServerWorld world, @Nullable BlockPos pos) {
        if (world == null || pos == null) {
            return false;
        }
        Biome biome = world.getBiome(pos);
        if (biome == null) {
            return false;
        }
        return canSpawnHorrors(biome.getRegistryName(), biome.getBiomeCategory());
    }

    public static boolean canSpawnHorrors(@Nullable ResourceLocation biomeId, @Nullable Biome.Category category) {
        if (category == Biome.Category.MUSHROOM
                || category == Biome.Category.OCEAN
                || category == Biome.Category.NETHER
                || category == Biome.Category.THEEND
                || category == Biome.Category.NONE) {
            return false;
        }
        if (THE_VOID.equals(biomeId)) {
            return false;
        }
        if (overrideLoaded && biomeId != null) {
            return ALLOWED_BIOMES.contains(biomeId);
        }
        if (biomeId != null && "minecraft".equals(biomeId.getNamespace())) {
            return DEFAULT_ALLOWED_BIOMES.contains(biomeId);
        }
        // Allow compatible non-excluded biomes from other mods when no override replaces the list
        return true;
    }
}
