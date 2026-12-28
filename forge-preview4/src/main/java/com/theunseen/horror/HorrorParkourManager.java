package com.theunseen.horror;

import com.theunseen.data.HorrorWorldData;
import com.theunseen.dimension.NightmareRealmManager;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.entity.HorrorGodEntity;
import com.theunseen.entity.UnseenEntity;
import com.theunseen.init.ModEntities;
import com.theunseen.init.ModGameRules;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.CinematicCuePacket;
import com.theunseen.network.packet.SyncHorrorStatePacket;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ArmorStandItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BoatItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MinecartItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.event.world.PistonEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class HorrorParkourManager {

    public static final int PARKOUR_Y = 82;
    private static final double FALL_THRESHOLD_Y = 64.0D;

    private static int ambientTimer = 80;

    private HorrorParkourManager() {
    }

    public static void resetRuntimeTimers() {
        ambientTimer = 80;
    }

    /**
     * Запускает финал 20-го дня: переносит в Overworld, сохраняет точки возврата,
     * строит паркур на Y = 215 + алтарь 15x15 + 3 Сердца Ужаса + Бога Ужаса.
     */
    public static void startParkour(MinecraftServer server, ServerPlayerEntity initiator) {
        if (server == null || initiator == null || !initiator.isAlive()) return;
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
        if (overworld == null || realm == null) {
            if (initiator != null) {
                initiator.sendMessage(
                        new StringTextComponent("[The Unseen] Nightmare Realm dimension is unavailable.")
                                .withStyle(TextFormatting.RED),
                        Util.NIL_UUID
                );
            }
            return;
        }

        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (!data.canStartFinalParkour()) return;
        ISeeYouTracker.clearAll(server);

        // Если старая арена осталась — предварительно очищаем внутри Nightmare Realm
        if (data.isParkourGenerated() && !data.getGeneratedBlocks().isEmpty()) {
            cleanupParkourBlocks(realm, data);
        }

        // Изолированный слот внутри Nightmare Realm (Z=160+, не пересекается с коридорами на Z=0..74)
        int slot = Math.floorMod(initiator.getUUID().hashCode(), 32);
        int originX = 512 + (slot * 128);
        int originZ = 160;

        // Предзагружаем чанки паркур-трассы до генерации
        for (int cx = (originX - 24) >> 4; cx <= (originX + 24) >> 4; cx++) {
            for (int cz = (originZ - 16) >> 4; cz <= (originZ + 148) >> 4; cz++) {
                realm.getChunk(cx, cz);
            }
        }

        // Генерируем готические руины паркура, чекпоинты и финальный алтарь строго внутри Nightmare Realm!
        buildParkourArena(realm, data, originX, PARKOUR_Y, originZ);
        data.setParkourActive(true);
        data.setCurseCleared(false);

        BlockPos startPos = data.getParkourStartPos();
        if (startPos == null) {
            startPos = new BlockPos(originX, PARKOUR_Y + 1, originZ);
        }

        // Телепортируем всех живых онлайн-игроков внутрь Nightmare Realm (безопасный ITeleporter!)
        List<ServerPlayerEntity> startPlayers = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : startPlayers) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.isSleeping()) {
                player.stopSleeping();
            }
            if (player.getPose() == Pose.SLEEPING) {
                player.setPose(Pose.STANDING);
            }
            if (player.isPassenger()) {
                player.stopRiding();
            }
            if (player.containerMenu != player.inventoryMenu) {
                player.closeContainer();
            }
            if (data.getReturnPosition(player.getUUID()) == null && !NightmareRealmManager.isInNightmareRealm(player)) {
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
            data.setPlayerCheckpoint(player.getUUID(), 0);

            ServerPlayerEntity moved = NightmareRealmManager.safeTeleport(
                    player, realm,
                    startPos.getX() + 0.5D,
                    startPos.getY() + 0.1D,
                    startPos.getZ() + 0.5D,
                    0.0F, 0.0F
            );
            if (moved != null) {
                player = moved;
            }
            player.fallDistance = 0.0F;
            player.setDeltaMovement(Vector3d.ZERO);
            player.hurtMarked = true;

            player.addEffect(new EffectInstance(Effects.BLINDNESS, 60, 0, false, true));
            player.sendMessage(
                    new TranslationTextComponent("message.theunseen.day20_start")
                            .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
            realm.playSound(
                    null,
                    startPos.getX() + 0.5D,
                    startPos.getY() + 1.0D,
                    startPos.getZ() + 0.5D,
                    SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundCategory.WEATHER,
                    2.5F,
                    0.65F
            );
        }

        // Спавним Бога Ужаса над центром финального алтаря в Nightmare Realm
        spawnHorrorGod(realm, data);

        HorrorEventHandler.syncAllPlayers(server);
    }

    private static void buildParkourArena(ServerWorld world, HorrorWorldData data,
                                          int startX, int baseY, int startZ) {
        Set<BlockPos> placedSet = new HashSet<BlockPos>();
        List<BlockPos> heartPositions = new ArrayList<BlockPos>();

        // 1. Детализированное готическое стартовое святилище 5x5 с колоннами, аркой, цепями и висячим основанием
        Random rng = new Random(world.getSeed() ^ (((long) startX) << 16) ^ startZ);
        buildStartSanctuary(world, placedSet, rng, startX, baseY, startZ);
        data.setParkourStartPos(new BlockPos(startX, baseY + 1, startZ));

        // 2. Модульная полоса кошмарных руин длиной ~98 блоков (по оси +Z) с 2 арочными чекпоинтами
        // (1.16.5 готическая палитра: полированный/треснувший чёрный камень, базальт, железные прутья, цепи, плиты)
        int curX = startX;
        int curY = baseY;
        int prevFrontZ = startZ + 2;
        int totalPlatforms = 24;
        int cp1Index = 8;   // ~35%
        int cp2Index = 17;  // ~70%

        for (int i = 0; i < totalPlatforms; i++) {
            if (i == cp1Index || i == cp2Index) {
                int cpCenterZ = prevFrontZ + 4;
                buildCheckpointShrine(world, placedSet, rng, curX, curY, cpCenterZ);
                BlockPos cpRespawn = new BlockPos(curX, curY + 1, cpCenterZ);
                if (i == cp1Index) {
                    data.setCheckpoint1Pos(cpRespawn);
                } else {
                    data.setCheckpoint2Pos(cpRespawn);
                }
                prevFrontZ = cpCenterZ + 1;
                continue;
            }

            // Гарантированно проходимый прыжок по ванильной физике спринт-прыжка Minecraft 1.16.5:
            // - подъём +1 -> только зазор 2 и боковое смещение |shiftX| <= 1
            // - зазор 3 -> только ровный/нисходящий (shiftY <= 0) и |shiftX| <= 1
            int airGap = (i % 3 == 2) ? 3 : 2;
            int shiftY = (airGap >= 3)
                    ? (rng.nextBoolean() ? 0 : -1)
                    : (rng.nextInt(3) - 1);
            if (shiftY > 0) {
                airGap = 2;
            }
            int shiftX = (airGap >= 3 || shiftY > 0)
                    ? (rng.nextInt(3) - 1)
                    : (rng.nextInt(3) - 1);
            if (Math.abs((curX + shiftX) - startX) > 4) {
                shiftX = -shiftX;
            }
            curY = MathHelper.clamp(curY + shiftY, baseY - 2, baseY + 6);
            curX += shiftX;
            int platZ = prevFrontZ + airGap + 1;

            int style = i % 4;
            if (style == 0) {
                buildRuinedArchIsland(world, placedSet, rng, curX, curY, platZ);
                prevFrontZ = platZ + 2;
            } else if (style == 1) {
                buildIronCageSegment(world, placedSet, rng, curX, curY, platZ);
                prevFrontZ = platZ + 1;
            } else if (style == 2) {
                buildBasaltSpireIsland(world, placedSet, rng, curX, curY, platZ);
                prevFrontZ = platZ + 1;
            } else {
                buildRuinedBridgeFragment(world, placedSet, rng, curX, curY, platZ);
                prevFrontZ = platZ + 2;
            }
        }

        // 3. Монументальная финальная арена-алтарь 15x15 (готические руины в бездне)
        int altarCenterX = curX;
        int altarY = curY;
        int altarCenterZ = prevFrontZ + 10;
        buildFinalAltarRuins(world, placedSet, heartPositions, rng, prevFrontZ, altarCenterX, altarY, altarCenterZ);

        data.setAltarCenterPos(new BlockPos(altarCenterX, altarY + 1, altarCenterZ));
        data.setHeartPositions(heartPositions);
        data.setGeneratedBlocks(new ArrayList<BlockPos>(placedSet));
        data.setParkourGenerated(true);
    }

    private static Block pickRuinBrick(Random rng) {
        int roll = rng.nextInt(6);
        if (roll == 0) return Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
        if (roll == 1) return Blocks.CRYING_OBSIDIAN;
        if (roll == 2) return Blocks.POLISHED_BASALT;
        if (roll == 3) return Blocks.CRACKED_NETHER_BRICKS;
        return Blocks.POLISHED_BLACKSTONE_BRICKS;
    }

    private static void buildStartSanctuary(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                            int startX, int baseY, int startZ) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean corner = (Math.abs(dx) == 2 && Math.abs(dz) == 2);
                boolean border = (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                Block block;
                if (corner) {
                    block = Blocks.CHISELED_POLISHED_BLACKSTONE;
                } else if (border) {
                    block = rng.nextInt(3) == 0 ? Blocks.BASALT : Blocks.OBSIDIAN;
                } else {
                    block = pickRuinBrick(rng);
                }
                placeTracked(world, placedSet, new BlockPos(startX + dx, baseY, startZ + dz), block.defaultBlockState());
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                placeTracked(world, placedSet, new BlockPos(startX + dx, baseY - 1, startZ + dz), Blocks.BLACKSTONE.defaultBlockState());
            }
        }
        placeTracked(world, placedSet, new BlockPos(startX, baseY - 2, startZ), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX, baseY - 3, startZ), Blocks.CHAIN.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX, baseY - 4, startZ), Blocks.CHAIN.defaultBlockState());

        for (int side : new int[]{-2, 2}) {
            placeTracked(world, placedSet, new BlockPos(startX + side, baseY + 1, startZ - 2), Blocks.POLISHED_BASALT.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(startX + side, baseY + 2, startZ - 2), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(startX + side, baseY + 3, startZ - 2), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(startX + side, baseY + 4, startZ - 2), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        }
        for (int dx = -1; dx <= 1; dx++) {
            placeTracked(world, placedSet, new BlockPos(startX + dx, baseY + 4, startZ - 2), Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
        }
        placeTracked(world, placedSet, new BlockPos(startX, baseY + 3, startZ - 2), Blocks.CHAIN.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX, baseY + 2, startZ - 2),
                Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, Boolean.TRUE));
        placeTracked(world, placedSet, new BlockPos(startX - 2, baseY + 1, startZ + 2), Blocks.IRON_BARS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX + 2, baseY + 1, startZ + 2), Blocks.IRON_BARS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX - 2, baseY + 2, startZ + 2), Blocks.SOUL_LANTERN.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(startX + 2, baseY + 2, startZ + 2), Blocks.SOUL_LANTERN.defaultBlockState());
    }

    private static void buildCheckpointShrine(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                              int curX, int curY, int cpCenterZ) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block b = (dx == 0 && dz == 0) ? Blocks.CRYING_OBSIDIAN
                        : ((Math.abs(dx) == 1 && Math.abs(dz) == 1) ? Blocks.CHISELED_POLISHED_BLACKSTONE : pickRuinBrick(rng));
                placeTracked(world, placedSet, new BlockPos(curX + dx, curY, cpCenterZ + dz), b.defaultBlockState());
            }
        }
        placeTracked(world, placedSet, new BlockPos(curX, curY - 1, cpCenterZ), Blocks.BASALT.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(curX, curY - 2, cpCenterZ), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(curX, curY - 3, cpCenterZ), Blocks.CHAIN.defaultBlockState());

        for (int side : new int[]{-2, 2}) {
            placeTracked(world, placedSet, new BlockPos(curX + side, curY, cpCenterZ), Blocks.OBSIDIAN.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(curX + side, curY + 1, cpCenterZ), Blocks.POLISHED_BASALT.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(curX + side, curY + 2, cpCenterZ), Blocks.IRON_BARS.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(curX + side, curY + 3, cpCenterZ), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(curX + side, curY + 4, cpCenterZ), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        }
        for (int dx = -1; dx <= 1; dx++) {
            placeTracked(world, placedSet, new BlockPos(curX + dx, curY + 4, cpCenterZ),
                    (dx == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICK_SLAB).defaultBlockState());
        }
        placeTracked(world, placedSet, new BlockPos(curX, curY + 3, cpCenterZ),
                Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, Boolean.TRUE));
        // Костры душ вынесены на верхушки боковых колонн, чтобы игрок не горел при приземлении на чекпоинт
        placeTracked(world, placedSet, new BlockPos(curX - 2, curY + 5, cpCenterZ), Blocks.SOUL_CAMPFIRE.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(curX + 2, curY + 5, cpCenterZ), Blocks.SOUL_CAMPFIRE.defaultBlockState());
    }

    /** Сегмент A: Разрушенная каменная арка 3x3 с боковыми колоннами, плитой и подвесным фонарём. */
    private static void buildRuinedArchIsland(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                              int x, int y, int z) {
        for (int dx = 0; dx <= 2; dx++) {
            for (int dz = 0; dz <= 2; dz++) {
                boolean cornerMissing = (dx == 2 && dz == 0 && rng.nextBoolean());
                if (cornerMissing) {
                    placeTracked(world, placedSet, new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
                } else {
                    placeTracked(world, placedSet, new BlockPos(x + dx, y, z + dz), pickRuinBrick(rng).defaultBlockState());
                }
            }
        }
        placeTracked(world, placedSet, new BlockPos(x + 1, y - 1, z + 1), Blocks.BASALT.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 1, y - 2, z + 1), Blocks.CHAIN.defaultBlockState());

        // Боковая обрушившаяся арка с полным просветом над площадкой (y+1 и y+2 полностью свободны)
        placeTracked(world, placedSet, new BlockPos(x - 1, y, z + 1), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 1, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 2, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 3, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 4, z + 1), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y + 4, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y + 3, z + 1),
                Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, Boolean.TRUE));
    }

    /** Сегмент B: Подвесная железная клетка 2x2 на цепях с прутьями по краям. */
    private static void buildIronCageSegment(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                             int x, int y, int z) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                placeTracked(world, placedSet, new BlockPos(x + dx, y, z + dz),
                        (dx == 0 && dz == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
            }
        }
        placeTracked(world, placedSet, new BlockPos(x - 1, y, z), Blocks.IRON_BARS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 1, z), Blocks.IRON_BARS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 2, y, z + 1), Blocks.IRON_BARS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 2, y + 1, z + 1), Blocks.IRON_BARS.defaultBlockState());

        // Подвесные цепи вверх и вниз
        for (int h = 1; h <= 3; h++) {
            placeTracked(world, placedSet, new BlockPos(x - 1, y + h + 1, z), Blocks.CHAIN.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(x, y - h, z), Blocks.CHAIN.defaultBlockState());
        }
        placeTracked(world, placedSet, new BlockPos(x + 2, y + 2, z + 1),
                rng.nextBoolean() ? Blocks.SOUL_LANTERN.defaultBlockState() : Blocks.REDSTONE_TORCH.defaultBlockState());
    }

    /** Сегмент C: Базальтовый шпиль 2x2 с рваным основанием и трещинами. */
    private static void buildBasaltSpireIsland(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                               int x, int y, int z) {
        placeTracked(world, placedSet, new BlockPos(x, y, z), Blocks.POLISHED_BASALT.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 1, y, z), Blocks.BASALT.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y, z + 1), Blocks.CRACKED_NETHER_BRICKS.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 1, y, z + 1), pickRuinBrick(rng).defaultBlockState());

        placeTracked(world, placedSet, new BlockPos(x, y - 1, z), Blocks.BASALT.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 1, y - 1, z + 1), Blocks.BLACKSTONE.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y - 2, z), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y - 3, z), Blocks.CHAIN.defaultBlockState());

        placeTracked(world, placedSet, new BlockPos(x + 2, y, z), Blocks.BLACKSTONE_SLAB.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x + 2, y + 1, z), Blocks.REDSTONE_TORCH.defaultBlockState());
    }

    /** Сегмент D: Обломок рухнувшего моста 2x3 с полублоками, прутьями и кровавым следом. */
    private static void buildRuinedBridgeFragment(ServerWorld world, Set<BlockPos> placedSet, Random rng,
                                                  int x, int y, int z) {
        for (int dz = 0; dz <= 2; dz++) {
            placeTracked(world, placedSet, new BlockPos(x, y, z + dz),
                    (dz == 1 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(x + 1, y, z + dz),
                    (dz == 2 ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.BASALT).defaultBlockState());
        }
        placeTracked(world, placedSet, new BlockPos(x - 1, y, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x - 1, y + 1, z + 1), Blocks.SOUL_LANTERN.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y - 1, z + 1), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(x, y - 2, z + 1), Blocks.CHAIN.defaultBlockState());
        if (rng.nextBoolean()) {
            placeTracked(world, placedSet, new BlockPos(x, y + 1, z + 2), Blocks.REDSTONE_WIRE.defaultBlockState());
        }
    }

    private static void buildFinalAltarRuins(ServerWorld world, Set<BlockPos> placedSet, List<BlockPos> heartPositions,
                                             Random rng, int prevFrontZ, int altarCenterX, int altarY, int altarCenterZ) {
        // Входной полуразрушенный мост с железными прутьями и цепями
        for (int z = prevFrontZ + 1; z <= altarCenterZ - 7; z++) {
            placeTracked(world, placedSet, new BlockPos(altarCenterX, altarY, z), pickRuinBrick(rng).defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(altarCenterX - 1, altarY, z), Blocks.BASALT.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(altarCenterX + 1, altarY, z), Blocks.BASALT.defaultBlockState());
            if ((z & 1) == 0) {
                placeTracked(world, placedSet, new BlockPos(altarCenterX - 2, altarY, z), Blocks.IRON_BARS.defaultBlockState());
                placeTracked(world, placedSet, new BlockPos(altarCenterX + 2, altarY, z), Blocks.IRON_BARS.defaultBlockState());
            }
        }

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                boolean corner = (Math.abs(dx) == 7 && Math.abs(dz) == 7);
                boolean rim = (Math.abs(dx) == 7 || Math.abs(dz) == 7);
                boolean ring = (Math.abs(dx) == 3 && Math.abs(dz) <= 3) || (Math.abs(dz) == 3 && Math.abs(dx) <= 3);
                Block floorBlock;
                if (corner) {
                    floorBlock = Blocks.CHISELED_POLISHED_BLACKSTONE;
                } else if (rim) {
                    floorBlock = rng.nextInt(3) == 0 ? Blocks.BASALT : Blocks.OBSIDIAN;
                } else if (ring) {
                    floorBlock = rng.nextInt(4) == 0 ? Blocks.CRACKED_NETHER_BRICKS : Blocks.NETHER_BRICKS;
                } else {
                    floorBlock = rng.nextInt(4) == 0
                            ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
                            : Blocks.POLISHED_BLACKSTONE_BRICKS;
                }
                placeTracked(world, placedSet, new BlockPos(altarCenterX + dx, altarY, altarCenterZ + dz), floorBlock.defaultBlockState());
            }
        }

        // 4 монументальные разрушенные угловые колонны с прутьями, цепями и огнём душ
        int[][] corners = new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}};
        for (int[] c : corners) {
            int px = altarCenterX + c[0];
            int pz = altarCenterZ + c[1];
            placeTracked(world, placedSet, new BlockPos(px, altarY + 1, pz), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            for (int h = 2; h <= 5; h++) {
                Block b = (h == 3 && rng.nextBoolean()) ? Blocks.POLISHED_BASALT : Blocks.OBSIDIAN;
                placeTracked(world, placedSet, new BlockPos(px, altarY + h, pz), b.defaultBlockState());
            }
            placeTracked(world, placedSet, new BlockPos(px, altarY + 6, pz), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(px, altarY + 7, pz), Blocks.SOUL_SAND.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(px, altarY + 8, pz), Blocks.SOUL_FIRE.defaultBlockState());
            for (int d = 1; d <= 4; d++) {
                placeTracked(world, placedSet, new BlockPos(px, altarY - d, pz), Blocks.CHAIN.defaultBlockState());
            }
        }

        // 3 пьедестала с «Сердцами Ужаса» (CRYING_OBSIDIAN на высоте +3) + кровавые дорожки к центру
        int[][] heartColumns = new int[][]{{-4, 0}, {4, 0}, {0, 5}};
        for (int[] hc : heartColumns) {
            int hx = altarCenterX + hc[0];
            int hz = altarCenterZ + hc[1];
            placeTracked(world, placedSet, new BlockPos(hx, altarY + 1, hz), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            placeTracked(world, placedSet, new BlockPos(hx, altarY + 2, hz), Blocks.OBSIDIAN.defaultBlockState());
            BlockPos heartPos = new BlockPos(hx, altarY + 3, hz);
            placeTracked(world, placedSet, heartPos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
            heartPositions.add(heartPos);

            int stepX = Integer.compare(altarCenterX, hx);
            int stepZ = Integer.compare(altarCenterZ, hz);
            for (int s = 1; s <= 3; s++) {
                BlockPos tracePos = new BlockPos(hx + stepX * s, altarY + 1, hz + stepZ * s);
                if (!tracePos.equals(new BlockPos(altarCenterX, altarY + 1, altarCenterZ))) {
                    placeTracked(world, placedSet, tracePos, Blocks.REDSTONE_WIRE.defaultBlockState());
                }
            }
        }

        // Огни душ и фонари по краям алтаря
        placeTracked(world, placedSet, new BlockPos(altarCenterX - 2, altarY, altarCenterZ - 2), Blocks.SOUL_SAND.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(altarCenterX - 2, altarY + 1, altarCenterZ - 2), Blocks.SOUL_FIRE.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(altarCenterX + 2, altarY, altarCenterZ - 2), Blocks.SOUL_SAND.defaultBlockState());
        placeTracked(world, placedSet, new BlockPos(altarCenterX + 2, altarY + 1, altarCenterZ - 2), Blocks.SOUL_FIRE.defaultBlockState());
    }

    private static void placeTracked(ServerWorld world, Set<BlockPos> placed, BlockPos pos, BlockState state) {
        BlockPos immutable = pos.immutable();
        if (!placed.contains(immutable) && !world.isEmptyBlock(immutable)) {
            return;
        }
        world.setBlock(immutable, state, 2);
        placed.add(immutable);
    }

    private static void spawnHorrorGod(ServerWorld world, HorrorWorldData data) {
        BlockPos altarCenter = data.getAltarCenterPos();
        if (altarCenter == null) {
            return;
        }

        // Жёсткий кап: максимум 1 живой HorrorGodEntity на активный бой
        if (data.getHorrorGodUuid() != null) {
            Entity oldBoss = world.getEntity(data.getHorrorGodUuid());
            if (oldBoss != null && oldBoss.isAlive()) {
                oldBoss.remove();
            }
        }
        List<Entity> duplicateBosses = world.getEntities(
                ModEntities.HORROR_GOD.get(),
                e -> e.isAlive() && e.blockPosition().distSqr(altarCenter) <= 96.0D * 96.0D
        );
        for (Entity dup : duplicateBosses) {
            dup.remove();
        }

        HorrorGodEntity boss = ModEntities.HORROR_GOD.get().create(world);
        if (boss == null) {
            return;
        }

        boss.setAltarAnchor(altarCenter);
        boss.moveTo(altarCenter.getX() + 0.5D, altarCenter.getY() + 2.5D, altarCenter.getZ() + 0.5D, 180.0F, 0.0F);
        if (world.addFreshEntity(boss)) {
            data.setHorrorGodUuid(boss.getUUID());
        }
    }

    /**
     * Серверный тик активного паркура 20-го дня: чекпоинты, падения, анти-элитры, голод, молнии, частицы Сердец.
     */
    public static void tickParkour(MinecraftServer server, ServerWorld overworld, HorrorWorldData data) {
        if (!data.isParkourActive()) {
            return;
        }
        ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
        if (data.isFinalParkourCompleted()) {
            // Recover an interrupted victory, without awarding the trophy twice.
            exitParkourAndCleanup(server);
            RitualManager.triggerEnding(server, "banishment");
            return;
        }
        if (realm == null) {
            // Never strand players or destroy blocks in the Overworld as an arena fallback.
            exitParkourAndCleanup(server);
            return;
        }
        // Переводим внутреннюю ссылку на измерение Кошмара — все блоки/частицы/босс строго там!
        ServerWorld arenaWorld = realm;

        // Частицы-маяки над оставшимися Сердцами Ужаса + багровые лучи связи, питающие Бога Ужаса
        if (arenaWorld.getGameTime() % 5 == 0) {
            Entity bossEntity = (data.getHorrorGodUuid() != null) ? arenaWorld.getEntity(data.getHorrorGodUuid()) : null;
            for (BlockPos heartPos : data.getHeartPositions()) {
                double hx = heartPos.getX() + 0.5D;
                double hy = heartPos.getY() + 1.0D;
                double hz = heartPos.getZ() + 0.5D;
                arenaWorld.sendParticles(ParticleTypes.CRIMSON_SPORE, hx, hy + 0.1D, hz, 6, 0.35D, 0.5D, 0.35D, 0.03D);
                arenaWorld.sendParticles(ParticleTypes.PORTAL, hx, hy - 0.1D, hz, 4, 0.3D, 0.4D, 0.3D, 0.04D);

                if (bossEntity != null && bossEntity.isAlive()) {
                    double bx = bossEntity.getX();
                    double by = bossEntity.getY() + 3.4D;
                    double bz = bossEntity.getZ();
                    for (int step = 1; step <= 8; step++) {
                        double frac = step / 9.0D;
                        double px = MathHelper.lerp(frac, hx, bx);
                        double py = MathHelper.lerp(frac, hy, by);
                        double pz = MathHelper.lerp(frac, hz, bz);
                        arenaWorld.sendParticles(ParticleTypes.CRIMSON_SPORE, px, py, pz, 1, 0.06D, 0.06D, 0.06D, 0.0D);
                        if (step % 2 == 0) {
                            arenaWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 1, 0.03D, 0.03D, 0.03D, 0.0D);
                        }
                    }
                }
            }
        }

        // Страховка: если игрок приблизился к алтарю, а босс не заспавнился — спавним
        BlockPos altarCenter = data.getAltarCenterPos();
        if (altarCenter != null && arenaWorld.getGameTime() % 20 == 0 && arenaWorld.isLoaded(altarCenter)) {
            boolean playerNearAltar = false;
            for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
                if (p.getLevel() == arenaWorld && p.blockPosition().distSqr(altarCenter) <= 44.0D * 44.0D) {
                    playerNearAltar = true;
                    break;
                }
            }
            if (playerNearAltar) {
                Entity existingBoss = (data.getHorrorGodUuid() != null) ? arenaWorld.getEntity(data.getHorrorGodUuid()) : null;
                if (!(existingBoss instanceof HorrorGodEntity) || !existingBoss.isAlive()) {
                    List<HorrorGodEntity> found = arenaWorld.getEntitiesOfClass(
                            HorrorGodEntity.class,
                            new AxisAlignedBB(altarCenter).inflate(32.0D),
                            HorrorGodEntity::isAlive
                    );
                    if (!found.isEmpty()) {
                        data.setHorrorGodUuid(found.get(0).getUUID());
                    } else {
                        spawnHorrorGod(arenaWorld, data);
                    }
                }
            }
        }

        boolean triggerAmbientFlash = (--ambientTimer <= 0);
        if (triggerAmbientFlash) {
            ambientTimer = 65 + arenaWorld.random.nextInt(55);
        }

        BlockPos cp1 = data.getCheckpoint1Pos();
        BlockPos cp2 = data.getCheckpoint2Pos();

        List<ServerPlayerEntity> tickPlayers = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : tickPlayers) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            // Защита от перехода в другие измерения во время паркура
            if (player.getLevel() != arenaWorld) {
                BlockPos respawn = data.getRespawnPosForPlayer(player.getUUID());
                if (respawn != null) {
                    NightmareRealmManager.safeTeleport(player, arenaWorld, respawn.getX() + 0.5D, respawn.getY() + 0.1D, respawn.getZ() + 0.5D, 0.0F, 0.0F);
                }
                continue;
            }

            // Подавление Night Vision, отключение потери голода и полёта на элитрах
            if (!player.isCreative() && !player.isSpectator()) {
                if (player.hasEffect(Effects.NIGHT_VISION)) {
                    player.removeEffect(Effects.NIGHT_VISION);
                }
                if (player.getFoodData().getFoodLevel() < 20) {
                    player.getFoodData().eat(20, 1.0F);
                }
                if (player.isFallFlying()) {
                    player.stopFallFlying();
                }
            }

            // Проверка достижения чекпоинтов
            int currentCp = data.getPlayerCheckpoint(player.getUUID());
            if (cp1 != null && currentCp < 1 && player.blockPosition().distSqr(cp1) <= 9.0D) {
                data.setPlayerCheckpoint(player.getUUID(), 1);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.checkpoint").withStyle(TextFormatting.AQUA),
                        Util.NIL_UUID
                );
                arenaWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 1.2F, 1.1F);
            } else if (cp2 != null && currentCp < 2 && player.blockPosition().distSqr(cp2) <= 9.0D) {
                data.setPlayerCheckpoint(player.getUUID(), 2);
                player.sendMessage(
                        new TranslationTextComponent("message.theunseen.checkpoint").withStyle(TextFormatting.AQUA),
                        Util.NIL_UUID
                );
                arenaWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 1.2F, 1.25F);
            }

            // Падение ниже Y = 64 -> мгновенный возврат на последний чекпоинт со скримером Бога Ужаса
            if (!player.isCreative() && !player.isSpectator() && player.getY() < FALL_THRESHOLD_Y) {
                BlockPos respawn = data.getRespawnPosForPlayer(player.getUUID());
                if (respawn != null) {
                    player.teleportTo(arenaWorld, respawn.getX() + 0.5D, respawn.getY() + 0.1D, respawn.getZ() + 0.5D, 0.0F, 0.0F);
                    player.fallDistance = 0.0F;
                    player.setDeltaMovement(Vector3d.ZERO);
                    player.hurtMarked = true;

                    player.sendMessage(
                            new TranslationTextComponent("message.theunseen.cannot_escape")
                                    .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
                            Util.NIL_UUID
                    );
                    arenaWorld.playSound(
                            null, respawn.getX() + 0.5D, respawn.getY() + 1.0D, respawn.getZ() + 0.5D,
                            ModSounds.SCREAMER.get(), SoundCategory.HOSTILE, 2.2F, 0.72F
                    );
                    ModNetworking.sendCinematicCue(
                            player, com.theunseen.network.packet.CinematicCuePacket.CUE_SCREAMER_VARIANT,
                            24, 1.0F, 2
                    );
                    ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                            20, false, 65.0F, false, false, true,
                            7, 10, 1, true, false, "YOU CANNOT ESCAPE"
                    ), false);
                }
            }

            // Атмосферные молнии за спиной, шёпот, силуэт преследователя и надписи FASTER / IT WATCHES
            if (triggerAmbientFlash) {
                Vector3d back = player.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
                double len = Math.max(0.01D, Math.sqrt(back.x * back.x + back.z * back.z));
                double lx = player.getX() + (back.x / len) * (8.0D + arenaWorld.random.nextDouble() * 6.0D);
                double lz = player.getZ() + (back.z / len) * (8.0D + arenaWorld.random.nextDouble() * 6.0D);

                LightningBoltEntity visualBolt = EntityType.LIGHTNING_BOLT.create(arenaWorld);
                if (visualBolt != null) {
                    visualBolt.moveTo(lx, PARKOUR_Y, lz);
                    visualBolt.setVisualOnly(true);
                    arenaWorld.addFreshEntity(visualBolt);
                }

                arenaWorld.playSound(
                        null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.WHISPER.get(), SoundCategory.HOSTILE, 1.4F, 0.6F
                );

                // Преследующий силуэт позади игрока на платформах (максимум 1)
                if (arenaWorld.getEntitiesOfClass(UnseenEntity.class, player.getBoundingBox().inflate(32.0D), UnseenEntity::isAlive).isEmpty()) {
                    UnseenEntity shadow = ModEntities.UNSEEN.get().create(arenaWorld);
                    if (shadow != null) {
                        shadow.moveTo(lx, player.getY(), lz, player.yRot, 0.0F);
                        shadow.setMode(UnseenEntity.MODE_CREEPING);
                        shadow.setTargetPlayer(player);
                        arenaWorld.addFreshEntity(shadow);
                    }
                }

                String flash = arenaWorld.random.nextBoolean() ? "FASTER" : "IT WATCHES";
                ModNetworking.sendHorrorState(player, new SyncHorrorStatePacket(
                        20, false, 65.0F, false, false, true,
                        0, 6, 1, true, false, flash
                ), false);
            }
        }
    }

    /**
     * Вызывается при убийстве Бога Ужаса: уборка всех блоков в небе, возврат игроков, выдача трофея.
     */
    public static void onHorrorGodDefeated(ServerWorld overworld, HorrorGodEntity boss) {
        MinecraftServer server = overworld.getServer();
        HorrorWorldData data = HorrorWorldData.get(overworld);
        if (!data.claimParkourVictory(boss.getUUID())) return;
        ServerWorld bossWorld = (boss.level instanceof ServerWorld) ? (ServerWorld) boss.level : overworld;

        // Вихрь частиц и гром
        bossWorld.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                boss.getX(), boss.getY() + 3.0D, boss.getZ(),
                80, 3.0D, 3.0D, 3.0D, 0.15D
        );
        bossWorld.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                boss.getX(), boss.getY() + 3.0D, boss.getZ(),
                90, 3.5D, 3.5D, 3.5D, 0.2D
        );
        bossWorld.playSound(
                null, boss.getX(), boss.getY(), boss.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 3.0F, 0.7F
        );

        // Удаляем оставшихся прислужников UnseenEntity на алтаре
        List<UnseenEntity> minions = bossWorld.getEntitiesOfClass(
                UnseenEntity.class,
                boss.getBoundingBox().inflate(48.0D),
                UnseenEntity::isAlive
        );
        for (UnseenEntity m : minions) {
            m.vanishWithSmoke(false);
        }

        // Возвращаем всех игроков на безопасные сохранённые координаты с откатом в Overworld при удалённом измерении
        List<ServerPlayerEntity> victoryPlayers = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : victoryPlayers) {
            data.unlockJournalBit(player.getUUID(), HorrorJournalData.BIT_ENTITY_HORROR_GOD);
            HorrorWorldData.SavedReturnPosition ret = data.getReturnPosition(player.getUUID());
            boolean needsReturn = ret != null || NightmareRealmManager.isInNightmareRealm(player);
            ServerPlayerEntity returned = needsReturn
                    ? NightmareRealmManager.returnPlayerFromSavedPosition(server, player, ret) : player;
            if (returned != null) {
                if (needsReturn && !NightmareRealmManager.isInNightmareRealm(returned)) data.removeReturnPosition(player.getUUID());
                player = returned;
            } else {
                player.fallDistance = 0.0F;
                player.setDeltaMovement(Vector3d.ZERO);
                player.hurtMarked = true;
                player.clearFire();
                player.invulnerableTime = Math.max(player.invulnerableTime, 60);
                player.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 60, 4, false, true));
                player.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 60, 0, false, false));
                player.addEffect(new EffectInstance(Effects.SLOW_FALLING, 100, 0, false, true));
            }

            ItemStack trophy = new ItemStack(ModItems.EYE_OF_HORROR_GOD.get());
            if (!player.inventory.add(trophy)) {
                player.drop(trophy, false);
            }
            ItemStack heart = new ItemStack(ModItems.ABYSSAL_HEART.get());
            if (!player.inventory.add(heart)) {
                player.drop(heart, false);
            }

            player.sendMessage(
                    new TranslationTextComponent("message.theunseen.boss_defeated")
                            .withStyle(TextFormatting.GOLD, TextFormatting.BOLD),
                    Util.NIL_UUID
            );
        }

        // Автоматическая зачистка всех сгенерированных блоков паркура внутри Nightmare Realm
        ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
        if (realm != null) cleanupParkourBlocks(realm, data);

        // Снятие проклятия и разблокировка концовки Banishment (Ending 1)
        data.setParkourActive(false);
        Day15NightmareHandler.resetTimers();
        RitualManager.triggerEnding(server, "banishment");
    }

    public static void cleanupParkourBlocks(ServerWorld overworld, HorrorWorldData data) {
        if (overworld == null || !NightmareRealmManager.NIGHTMARE_REALM.equals(overworld.dimension())) return;
        List<BlockPos> blocks = new ArrayList<BlockPos>(data.getGeneratedBlocks());
        // Удаляем сверху вниз, чтобы фонари/факелы/огонь не выпадали предметами
        blocks.sort((a, b) -> Integer.compare(b.getY(), a.getY()));
        for (BlockPos pos : blocks) {
            if (!overworld.isLoaded(pos)) {
                overworld.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            }
            if (!overworld.isEmptyBlock(pos)) {
                overworld.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        data.clearGeneratedBlocks();
    }

    public static void exitParkourAndCleanup(MinecraftServer server) {
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
        ServerWorld arenaWorld = realm;
        HorrorWorldData data = HorrorWorldData.get(overworld);

        if (arenaWorld != null && data.getHorrorGodUuid() != null) {
            Entity boss = arenaWorld.getEntity(data.getHorrorGodUuid());
            if (boss != null && boss.isAlive()) {
                boss.remove();
            }
        }
        List<Entity> skyEntities = new ArrayList<Entity>();
        if (arenaWorld != null) {
            skyEntities.addAll(arenaWorld.getEntities(ModEntities.HORROR_GOD.get(), e -> true));
            skyEntities.addAll(arenaWorld.getEntities(ModEntities.UNSEEN.get(), e -> e.getY() >= FALL_THRESHOLD_Y - 10.0D));
        }
        for (Entity entity : skyEntities) {
            entity.remove();
        }

        List<ServerPlayerEntity> exitPlayers = new ArrayList<ServerPlayerEntity>(server.getPlayerList().getPlayers());
        for (ServerPlayerEntity player : exitPlayers) {
            HorrorWorldData.SavedReturnPosition ret = data.getReturnPosition(player.getUUID());
            if (ret != null || NightmareRealmManager.isInNightmareRealm(player)) {
                ServerPlayerEntity returned = NightmareRealmManager.returnPlayerFromSavedPosition(server, player, ret);
                if (returned != null && !NightmareRealmManager.isInNightmareRealm(returned)) data.removeReturnPosition(player.getUUID());
            }
        }

        if (arenaWorld != null && (data.isParkourGenerated() || !data.getGeneratedBlocks().isEmpty())) {
            cleanupParkourBlocks(arenaWorld, data);
        }
        data.setParkourActive(false);
    }

    public static void resetAll(MinecraftServer server) {
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }

        HorrorWorldData data = HorrorWorldData.get(overworld);
        ISeeYouTracker.clearAll(server);
        com.theunseen.horror.sequence.BedsideNightmareSequence.clearAll(server);
        com.theunseen.horror.sequence.CabinSiegeSequence.clearAll(server);
        com.theunseen.horror.sequence.SubterraneanEchoSystem.clearAll();
        HorrorPacingEngine.clearAll();
        HorrorEventHandler.clearTransientOnReset(server);
        Day15NightmareHandler.resetTimers();

        if (data.isParkourActive() || data.isParkourGenerated() || !data.getGeneratedBlocks().isEmpty()) {
            exitParkourAndCleanup(server);
        }
        NightmareRealmManager.releaseAllFromNightmare(server);

        for (ServerWorld world : server.getAllLevels()) {
            List<Entity> toRemove = new ArrayList<Entity>();
            for (Entity candidate : world.getAllEntities()) {
                if (HorrorEventHandler.isHorrorEntity(candidate)) toRemove.add(candidate);
            }
            for (Entity entity : toRemove) {
                entity.remove();
            }
        }

        for (ServerPlayerEntity p : server.getPlayerList().getPlayers()) {
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_DAY21_SKY, 0, 0.0F, 0);
            ModNetworking.sendCinematicCue(p, CinematicCuePacket.CUE_ABSOLUTE_SILENCE, 0, 0.0F, 0);
        }
        data.resetAll();
        overworld.setDayTime(1000L);
        overworld.setWeatherParameters(12000, 0, false, false);
        HorrorEventHandler.syncAllPlayers(server);
    }

    // ==================== ПЕРЕХВАТ ФАТАЛЬНОГО УДАРА ДО ТОТЕМА (HIGHEST) ====================

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFatalDamagePreTotem(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.isCreative() || player.isSpectator()
                || player.getLevel() == null || player.getLevel().getServer() == null) {
            return;
        }
        float incoming = event.getAmount();
        float effectiveHp = player.getHealth() + Math.max(0.0F, player.getAbsorptionAmount());
        if (!Float.isFinite(incoming) || (effectiveHp - incoming) > 0.0F) {
            return;
        }
        MinecraftServer server = player.getLevel().getServer();
        ServerWorld overworld = server.getLevel(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        HorrorWorldData data = HorrorWorldData.get(overworld);

        // Случай A: активный паркур — перехват падения/молнии/бездны ДО активации Тотема Бессмертия
        if (data.isParkourActive()) {
            DamageSource src = event.getSource();
            if (src == DamageSource.FALL || src == DamageSource.OUT_OF_WORLD || src == DamageSource.LIGHTNING_BOLT) {
                event.setAmount(0.0F);
                event.setCanceled(true);
                player.setHealth(Math.max(6.0F, player.getHealth()));
                BlockPos respawn = data.getRespawnPosForPlayer(player.getUUID());
                if (respawn != null) {
                    ServerWorld realm = server.getLevel(NightmareRealmManager.NIGHTMARE_REALM);
                    if (realm == null) {
                        exitParkourAndCleanup(server);
                        return;
                    }
                    ServerWorld dest = realm;
                    NightmareRealmManager.safeTeleport(player, dest, respawn.getX() + 0.5D, respawn.getY() + 0.1D, respawn.getZ() + 0.5D, 0.0F, 0.0F);
                }
            }
            return;
        }

        // Случай B: 20-й день — скриптовый захват в паркур при фатальном ударе монстра ДО Тотема
        if (data.canStartFinalParkour()
                && server.getLevel(NightmareRealmManager.NIGHTMARE_REALM) != null
                && overworld.getDifficulty() != Difficulty.PEACEFUL
                && ModGameRules.isCountdownEnabled(overworld)
                && ModGameRules.canUnseenSpawn(overworld)
                && HorrorEventHandler.getEffectiveProgressionDay(overworld) >= com.theunseen.config.ModConfig.getFinalParkourDay()) {
            Entity attacker = event.getSource().getEntity();
            boolean horrorHit = attacker instanceof UnseenEntity
                    || attacker instanceof FrenziedEntity
                    || attacker instanceof HorrorGodEntity
                    || ISeeYouTracker.isActiveFor(player.getUUID());
            if (horrorHit) {
                event.setAmount(0.0F);
                event.setCanceled(true);
                if (player.isSleeping()) {
                    player.stopSleeping();
                }
                if (player.getPose() == Pose.SLEEPING) {
                    player.setPose(Pose.STANDING);
                }
                player.setHealth(Math.max(8.0F, player.getMaxHealth() * 0.5F));
                player.clearFire();
                startParkour(server, player);
            }
        }
    }

    // ==================== ЖЁСТКИЙ АНТИ-ЧИТ НА ВРЕМЯ ПАРКУРА ====================

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        HorrorWorldData data = HorrorWorldData.get(world);
        if (!data.isParkourActive()) {
            return;
        }
        if (event.getEntity() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntity();
            if (!player.isCreative()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onHeartBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getPlayer() == null || event.getPlayer().level.isClientSide) {
            return;
        }
        if (!(event.getPlayer().level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getPlayer().level;
        HorrorWorldData data = HorrorWorldData.get(world);
        if (data.isParkourActive() && data.isHeartPosition(event.getPos())) {
            // Сердца Ужаса на колоннах можно разбить любым инструментом за ~2.5 секунды
            event.setNewSpeed(Math.max(event.getOriginalSpeed(), 65.0F));
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        HorrorWorldData data = HorrorWorldData.get(world);
        if (!data.isParkourActive()) {
            return;
        }

        BlockPos pos = event.getPos();
        if (data.isHeartPosition(pos)) {
            // Разрешаем ломать 3 Сердца Ужаса на колоннах алтаря (удаляем напрямую без дропа халявного обсидиана)
            data.removeHeartPosition(pos);
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            event.setCanceled(true);
            int remaining = data.getRemainingHeartsCount();

            world.sendParticles(
                    ParticleTypes.LARGE_SMOKE,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    25, 0.6D, 0.6D, 0.6D, 0.08D
            );
            world.playSound(
                    null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    ModSounds.GOD_ROAR.get(), SoundCategory.HOSTILE, 2.5F, 0.7F
            );

            TranslationTextComponent announcement = (remaining > 0)
                    ? new TranslationTextComponent("message.theunseen.heart_destroyed", remaining)
                    : new TranslationTextComponent("message.theunseen.hearts_all_destroyed");
            announcement.withStyle(remaining > 0 ? TextFormatting.RED : TextFormatting.GOLD, TextFormatting.BOLD);

            for (ServerPlayerEntity p : world.getServer().getPlayerList().getPlayers()) {
                p.sendMessage(announcement, Util.NIL_UUID);
            }
            return;
        }

        if (!event.getPlayer().isCreative()) {
            event.setCanceled(true);
        }
    }

    private static boolean isForbiddenParkourItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == Items.ENDER_PEARL
                || item == Items.CHORUS_FRUIT
                || item == Items.END_CRYSTAL
                || (item == Items.TRIDENT && EnchantmentHelper.getRiptide(stack) > 0)
                || item instanceof BucketItem
                || item instanceof BoatItem
                || item instanceof MinecartItem
                || item instanceof FireworkRocketItem
                || item instanceof BlockItem
                || item instanceof FlintAndSteelItem
                || item instanceof FireChargeItem
                || item instanceof ArmorStandItem;
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getWorld().isClientSide || !(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        PlayerEntity player = event.getPlayer();
        if (player.isCreative()) {
            return;
        }

        HorrorWorldData data = HorrorWorldData.get((ServerWorld) event.getWorld());
        if (!data.isParkourActive()) {
            return;
        }

        if (isForbiddenParkourItem(event.getItemStack())) {
            event.setCanceled(true);
            player.displayClientMessage(
                    new TranslationTextComponent("message.theunseen.abyss_rejects").withStyle(TextFormatting.DARK_RED),
                    true
            );
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isClientSide || !(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        PlayerEntity player = event.getPlayer();
        if (player.isCreative()) {
            return;
        }

        HorrorWorldData data = HorrorWorldData.get((ServerWorld) event.getWorld());
        if (!data.isParkourActive()) {
            return;
        }

        if (isForbiddenParkourItem(event.getItemStack())) {
            event.setCanceled(true);
            player.displayClientMessage(
                    new TranslationTextComponent("message.theunseen.abyss_rejects").withStyle(TextFormatting.DARK_RED),
                    true
            );
        }
    }

    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative()
                    && HorrorWorldData.get(player.getLevel()).isParkourActive()
                    && isForbiddenParkourItem(event.getItem())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative()
                    && HorrorWorldData.get(player.getLevel()).isParkourActive()
                    && isForbiddenParkourItem(event.getItem())) {
                event.setCanceled(true);
                player.stopUsingItem();
            }
        }
    }

    @SubscribeEvent
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative()
                    && HorrorWorldData.get(player.getLevel()).isParkourActive()
                    && isForbiddenParkourItem(event.getItem())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getWorld() instanceof ServerWorld) {
            HorrorWorldData data = HorrorWorldData.get((ServerWorld) event.getWorld());
            if (data.isParkourActive()) {
                event.getAffectedBlocks().clear();
            }
        }
    }

    @SubscribeEvent
    public static void onPistonPre(PistonEvent.Pre event) {
        if (event.getWorld() instanceof ServerWorld) {
            HorrorWorldData data = HorrorWorldData.get((ServerWorld) event.getWorld());
            if (data.isParkourActive()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEnderPearlTeleport(EntityTeleportEvent.EnderPearl event) {
        if (event.getPlayer() != null && !event.getPlayer().isCreative()) {
            HorrorWorldData data = HorrorWorldData.get(event.getPlayer().getLevel());
            if (data.isParkourActive()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onChorusTeleport(EntityTeleportEvent.ChorusFruit event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
            if (!player.isCreative() && HorrorWorldData.get(player.getLevel()).isParkourActive()) {
                event.setCanceled(true);
            }
        }
    }
}
