package com.theunseen.nightfall.weapon;

import com.theunseen.config.ModConfig;
import com.theunseen.horror.HorrorEventHandler;
import com.theunseen.init.ModItems;
import com.theunseen.init.ModSounds;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallEffectCuePacket;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.combat.CreatureWeaknessEngine;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Util;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 100% server-authoritative weapon action validator & reload state machine.
 * Enforces fire rate, blocks shooting while reloading, cancels reloads safely on swap/drop/death/logout/melee
 * with zero ammo loss or duping, and synchronizes exact animation durations to clients.
 */
public final class NightfallWeaponServerHandler {

    public static final class ActiveReload {
        public final int slotIndex;
        public final Item expectedItem;
        public final NightfallWeaponSpec spec;
        public final NightfallAmmoType targetAmmo;
        public final boolean emptyReload;
        public final int totalTicks;
        public int ticksRemaining;

        ActiveReload(int slotIndex, Item expectedItem, NightfallWeaponSpec spec,
                     NightfallAmmoType targetAmmo, boolean emptyReload, int totalTicks) {
            this.slotIndex = slotIndex;
            this.expectedItem = expectedItem;
            this.spec = spec;
            this.targetAmmo = targetAmmo;
            this.emptyReload = emptyReload;
            this.totalTicks = Math.max(1, totalTicks);
            this.ticksRemaining = this.totalTicks;
        }
    }

    private static final Map<UUID, Long> LAST_FIRE_TICK = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, Long> LAST_MELEE_TICK = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, ActiveReload> ACTIVE_RELOADS = new ConcurrentHashMap<UUID, ActiveReload>();

    private NightfallWeaponServerHandler() {
    }

    public static boolean isReloading(UUID id) {
        return id != null && ACTIVE_RELOADS.containsKey(id);
    }

    public static void clearPlayer(UUID id) {
        if (id != null) {
            LAST_FIRE_TICK.remove(id);
            LAST_MELEE_TICK.remove(id);
            ACTIVE_RELOADS.remove(id);
        }
    }

    public static void clearAll() {
        LAST_FIRE_TICK.clear();
        LAST_MELEE_TICK.clear();
        ACTIVE_RELOADS.clear();
        NightfallProjectileEntity.ACTIVE_COUNT.set(0);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE_RELOADS.isEmpty()) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            ACTIVE_RELOADS.clear();
            return;
        }
        Iterator<Map.Entry<UUID, ActiveReload>> it = ACTIVE_RELOADS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ActiveReload> entry = it.next();
            UUID id = entry.getKey();
            ActiveReload reload = entry.getValue();
            ServerPlayerEntity player = server.getPlayerList().getPlayer(id);
            if (player == null || !player.isAlive() || player.isSpectator()) {
                it.remove();
                continue;
            }
            if (player.inventory.selected != reload.slotIndex) {
                it.remove();
                ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_RELOAD_CANCEL, 0.0F, 0));
                continue;
            }
            ItemStack held = player.getMainHandItem();
            if (held.isEmpty() || held.getItem() != reload.expectedItem) {
                it.remove();
                ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_RELOAD_CANCEL, 0.0F, 0));
                continue;
            }
            reload.ticksRemaining--;
            if (reload.ticksRemaining <= 0) {
                it.remove();
                finishReload(player, held, reload);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            clearPlayer(event.getEntityLiving().getUUID());
        }
    }

    private static void cancelReloadIfActive(ServerPlayerEntity player) {
        if (ACTIVE_RELOADS.remove(player.getUUID()) != null) {
            ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_RELOAD_CANCEL, 0.0F, 0));
        }
    }

    public static void handle(ServerPlayerEntity player, NightfallWeaponActionPacket msg) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (msg.action == NightfallWeaponActionPacket.ACTION_EXO_PULSE) {
            handleExoPulse(player);
            return;
        }
        if (held.isEmpty() || !(held.getItem() instanceof NightfallWeaponItem)) {
            cancelReloadIfActive(player);
            return;
        }
        NightfallWeaponItem item = (NightfallWeaponItem) held.getItem();
        NightfallWeaponSpec spec = item.spec;
        ServerWorld world = player.getLevel();
        long now = world.getGameTime();

        switch (msg.action) {
            case NightfallWeaponActionPacket.ACTION_FIRE:
                handleFire(player, world, held, spec, now);
                break;
            case NightfallWeaponActionPacket.ACTION_RELOAD:
                handleReloadStart(player, world, held, spec);
                break;
            case NightfallWeaponActionPacket.ACTION_TOGGLE_MODE:
                if (spec.autoCapable && !ACTIVE_RELOADS.containsKey(player.getUUID())) {
                    boolean next = !NightfallWeaponItem.isAutoMode(held, spec);
                    NightfallWeaponItem.setAutoMode(held, next);
                    world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                            ModSounds.GUN_MODE_SWITCH.get(), SoundCategory.PLAYERS, 0.85F, next ? 1.12F : 0.92F);
                    ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_MODE_SWITCH, 0.0F, 8));
                    player.displayClientMessage(new TranslationTextComponent(next ? "hud.theunseen.mode_auto" : "hud.theunseen.mode_semi")
                            .withStyle(TextFormatting.GOLD), true);
                }
                break;
            case NightfallWeaponActionPacket.ACTION_UNJAM:
                if (NightfallWeaponItem.isJammed(held)) {
                    cancelReloadIfActive(player);
                    NightfallWeaponItem.setJammed(held, false);
                    NightfallWeaponItem.setHeat(held, Math.max(0.0F, NightfallWeaponItem.getHeat(held) - 35.0F));
                    ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_UNJAM, 0.0F, 18));
                    world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                            ModSounds.GUN_BOLT_CYCLE.get(), SoundCategory.PLAYERS, 0.95F, 1.15F);
                }
                break;
            case NightfallWeaponActionPacket.ACTION_MELEE:
                cancelReloadIfActive(player);
                handleMelee(player, world, held, now);
                break;
            case NightfallWeaponActionPacket.ACTION_INSPECT:
                if (!ACTIVE_RELOADS.containsKey(player.getUUID())) {
                    world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                            ModSounds.GUN_INSPECT.get(), SoundCategory.PLAYERS, 0.70F, 1.0F);
                    ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_INSPECT, 0.0F, 42));
                }
                break;
            case NightfallWeaponActionPacket.ACTION_SET_ATTACHMENT:
                cancelReloadIfActive(player);
                handleSetAttachment(player, held, msg.arg);
                break;
            case NightfallWeaponActionPacket.ACTION_REPAIR_WORKBENCH:
                cancelReloadIfActive(player);
                handleRepair(player, held);
                break;
            default:
                break;
        }
    }

    private static void handleFire(ServerPlayerEntity player, ServerWorld world, ItemStack held, NightfallWeaponSpec spec, long now) {
        // Strictly block shooting during server-side reload!
        if (ACTIVE_RELOADS.containsKey(player.getUUID())) {
            return;
        }
        Long prev = LAST_FIRE_TICK.get(player.getUUID());
        if (prev != null && (now - prev) < spec.fireIntervalTicks) {
            return;
        }
        if (NightfallWeaponItem.isJammed(held)) {
            world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                    ModSounds.GUN_JAM.get(), SoundCategory.PLAYERS, 0.95F, 0.95F);
            ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_JAM, 0.25F, 10));
            return;
        }
        int curAmmo = NightfallWeaponItem.getAmmo(held);
        if (curAmmo <= 0) {
            world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                    ModSounds.GUN_DRYFIRE.get(), SoundCategory.PLAYERS, 0.9F, 1.08F);
            return;
        }
        if (NightfallProjectileEntity.ACTIVE_COUNT.get() + spec.pellets > ModConfig.getMaxActiveNightfallProjectiles()) {
            return;
        }

        LAST_FIRE_TICK.put(player.getUUID(), now);

        // Compute attachment modifiers strictly on server
        float dmg = spec.damage;
        float spread = spec.spreadDeg;
        float noise = spec.noiseRadius;
        float heatAdd = spec.heatPerShot;
        boolean suppressed = false;
        for (NightfallAttachment.Slot s : NightfallAttachment.Slot.values()) {
            NightfallAttachment a = NightfallWeaponItem.getAttachment(held, s);
            if (a != null) {
                dmg *= (1.0F + a.damageBonus);
                spread *= Math.max(0.25F, 1.0F + a.spreadDelta);
                noise *= Math.max(0.30F, 1.0F + a.noiseDelta);
                heatAdd *= Math.max(0.50F, 1.0F + a.heatDelta);
                if (a == NightfallAttachment.SUPPRESSOR) {
                    suppressed = true;
                }
            }
        }

        float newHeat = Math.min(100.0F, NightfallWeaponItem.getHeat(held) + heatAdd);
        NightfallWeaponItem.setHeat(held, newHeat);

        // Wear & overheat jam roll (never unfair on fresh/cool weapons)
        float wearFrac = held.getDamageValue() / (float) Math.max(1, held.getMaxDamage());
        float jamChance = spec.jamChanceBase * (wearFrac * 1.4F + (newHeat >= 85.0F ? 2.5F : 0.0F));
        if (newHeat >= 96.0F || (jamChance > 0.005F && world.random.nextFloat() < jamChance)) {
            NightfallWeaponItem.setJammed(held, true);
            world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                    ModSounds.GUN_JAM.get(), SoundCategory.PLAYERS, 1.0F, 0.90F);
            ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_JAM, spec.recoilDeg, 14));
            player.displayClientMessage(new TranslationTextComponent("tooltip.theunseen.nf_jammed")
                    .withStyle(TextFormatting.RED), true);
            return;
        }

        NightfallWeaponItem.setAmmo(held, curAmmo - 1, spec);
        NightfallAmmoType ammoType = NightfallWeaponItem.getAmmoType(held, spec);
        Vector3d look = player.getLookAngle();
        Vector3d right = new Vector3d(-look.z, 0, look.x);
        right = right.lengthSqr() < 1.0E-8D ? new Vector3d(1, 0, 0) : right.normalize();
        Vector3d up = look.cross(right).normalize();
        for (int p = 0; p < spec.pellets; p++) {
            float yawOff = (world.random.nextFloat() - 0.5F) * 2.0F * spread * 0.01745F;
            float pitchOff = (world.random.nextFloat() - 0.5F) * 2.0F * spread * 0.01745F;
            Vector3d dir = look.add(right.scale(yawOff)).add(up.scale(pitchOff)).normalize();
            NightfallProjectileEntity proj = new NightfallProjectileEntity(world, player, dmg, ammoType, spec);
            proj.setDeltaMovement(dir.scale(2.8D));
            world.addFreshEntity(proj);
        }

        held.hurtAndBreak(1, player, pl -> pl.broadcastBreakEvent(player.getUsedItemHand()));
        world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                suppressed ? ModSounds.GUN_SUPPRESSED.get() : spec.fireSound.get(),
                SoundCategory.PLAYERS, suppressed ? 0.72F : 1.90F, 0.95F + world.random.nextFloat() * 0.10F);

        ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(
                NightfallEffectCuePacket.ANIM_FIRE,
                spec.recoilDeg * (float) ModConfig.getWeaponRecoilMultiplier(),
                spec.fireIntervalTicks
        ));
        if (spec.boltCycle && (curAmmo - 1) > 0) {
            world.playSound(null, player.getX(), player.getY() + 1.35D, player.getZ(),
                    ModSounds.GUN_BOLT_CYCLE.get(), SoundCategory.PLAYERS, 0.78F,
                    spec == NightfallWeaponSpec.NF12_REAPER ? 0.85F : 1.05F);
            ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(
                    NightfallEffectCuePacket.ANIM_BOLT_CYCLE,
                    0.0F,
                    Math.max(8, spec.fireIntervalTicks - 4)
            ));
        }
        CreatureWeaknessEngine.onGunfireAlert(world, player, noise);
    }

    private static void handleReloadStart(ServerPlayerEntity player, ServerWorld world, ItemStack held, NightfallWeaponSpec spec) {
        if (ACTIVE_RELOADS.containsKey(player.getUUID())) {
            return;
        }
        int cap = NightfallWeaponItem.getEffectiveMagCapacity(held, spec);
        int cur = NightfallWeaponItem.getAmmo(held);
        if (cur >= cap) {
            return;
        }
        NightfallAmmoType preferred = NightfallWeaponItem.getAmmoType(held, spec);
        ItemStack ammoStack = findAmmoInInventory(player, preferred);
        if (ammoStack.isEmpty()) {
            for (NightfallAmmoType alt : spec.allowedAmmo) {
                ammoStack = findAmmoInInventory(player, alt);
                if (!ammoStack.isEmpty()) {
                    preferred = alt;
                    break;
                }
            }
        }
        if (ammoStack.isEmpty() && !player.isCreative()) {
            world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                    ModSounds.GUN_DRYFIRE.get(), SoundCategory.PLAYERS, 0.8F, 0.92F);
            return;
        }
        boolean empty = (cur == 0);
        ActiveReload ar = new ActiveReload(player.inventory.selected, held.getItem(), spec, preferred, empty, spec.reloadTicks);
        ACTIVE_RELOADS.put(player.getUUID(), ar);

        world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                spec.reloadSound.get(), SoundCategory.PLAYERS, 0.95F, 1.0F);
        ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(
                empty ? NightfallEffectCuePacket.ANIM_EMPTY_RELOAD : NightfallEffectCuePacket.ANIM_RELOAD,
                0.0F,
                spec.reloadTicks
        ));
    }

    private static void finishReload(ServerPlayerEntity player, ItemStack held, ActiveReload reload) {
        NightfallWeaponSpec spec = reload.spec;
        int cap = NightfallWeaponItem.getEffectiveMagCapacity(held, spec);
        int cur = NightfallWeaponItem.getAmmo(held);
        if (cur >= cap) {
            return;
        }
        NightfallAmmoType currentType = NightfallWeaponItem.getAmmoType(held, spec);
        NightfallAmmoType target = reload.targetAmmo;
        ItemStack ammoStack = findAmmoInInventory(player, target);
        if (ammoStack.isEmpty() && !player.isCreative()) {
            ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_RELOAD_CANCEL, 0.0F, 0));
            return;
        }
        if (cur > 0 && currentType != target && !player.isCreative()) {
            ItemStack refund = createAmmoStack(currentType, cur);
            if (!refund.isEmpty() && !player.inventory.add(refund)) {
                player.drop(refund, false);
            }
            cur = 0;
        }
        int need = cap - cur;
        int taken = player.isCreative() ? need : 0;
        while (taken < need && !ammoStack.isEmpty()) {
            int part = Math.min(need - taken, ammoStack.getCount());
            ammoStack.shrink(part);
            taken += part;
            if (taken < need) ammoStack = findAmmoInInventory(player, target);
        }
        NightfallWeaponItem.setAmmoType(held, target);
        NightfallWeaponItem.setAmmo(held, cur + taken, spec);
        NightfallWeaponItem.setHeat(held, Math.max(0.0F, NightfallWeaponItem.getHeat(held) - 25.0F));

        ServerWorld world = player.getLevel();
        world.playSound(null, player.getX(), player.getY() + 1.4D, player.getZ(),
                ModSounds.GUN_RELOAD_DONE.get(), SoundCategory.PLAYERS, 0.90F, 1.0F);
        ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_RELOAD_DONE, 0.0F, 6));
    }

    private static ItemStack findAmmoInInventory(ServerPlayerEntity player, NightfallAmmoType type) {
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            ItemStack s = player.inventory.getItem(i);
            if (!s.isEmpty() && s.getItem() instanceof NightfallAmmoItem) {
                if (((NightfallAmmoItem) s.getItem()).ammoType == type) {
                    return s;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void handleMelee(ServerPlayerEntity player, ServerWorld world, ItemStack held, long now) {
        Long prev = LAST_MELEE_TICK.get(player.getUUID());
        if (prev != null && (now - prev) < 18L) {
            return;
        }
        LAST_MELEE_TICK.put(player.getUUID(), now);
        ModNetworking.sendToPlayer(player, new NightfallEffectCuePacket(NightfallEffectCuePacket.ANIM_MELEE, 0.8F, 10));
        Vector3d center = player.getEyePosition(1.0F).add(player.getLookAngle().scale(2.0D));
        List<LivingEntity> hits = world.getEntitiesOfClass(LivingEntity.class, new AxisAlignedBB(center, center).inflate(1.5D),
                e -> e != player && e.isAlive());
        for (LivingEntity t : hits) {
            t.hurt(DamageSource.playerAttack(player), 4.0F);
            t.knockback(0.6F, player.getX() - t.getX(), player.getZ() - t.getZ());
        }
    }

    private static void handleSetAttachment(ServerPlayerEntity player, ItemStack held, String attId) {
        NightfallAttachment att = NightfallAttachment.fromId(attId);
        if (att == null) {
            return;
        }
        ItemStack found = ItemStack.EMPTY;
        if (!player.isCreative()) {
            for (int i = 0; i < player.inventory.getContainerSize(); i++) {
                ItemStack s = player.inventory.getItem(i);
                if (!s.isEmpty() && s.getItem() instanceof NightfallAttachmentItem
                        && ((NightfallAttachmentItem) s.getItem()).attachment == att) {
                    found = s;
                    break;
                }
            }
            if (found.isEmpty()) {
                return;
            }
            found.shrink(1);
        }
        NightfallAttachment prev = NightfallWeaponItem.getAttachment(held, att.slot);
        if (prev != null && !player.isCreative()) {
            ItemStack ret = createAttachmentStack(prev);
            if (!ret.isEmpty() && !player.inventory.add(ret)) {
                player.drop(ret, false);
            }
        }
        NightfallWeaponItem.setAttachment(held, att.slot, att);
        player.sendMessage(new TranslationTextComponent("message.theunseen.nf_attached",
                new TranslationTextComponent("item.theunseen." + att.itemId)).withStyle(TextFormatting.AQUA), Util.NIL_UUID);
    }

    private static void handleRepair(ServerPlayerEntity player, ItemStack held) {
        if (held.getDamageValue() <= 0) {
            return;
        }
        if (!player.isCreative()) {
            boolean paid = false;
            for (int i = 0; i < player.inventory.getContainerSize(); i++) {
                ItemStack s = player.inventory.getItem(i);
                if (!s.isEmpty() && s.getItem() == net.minecraft.item.Items.IRON_INGOT) {
                    s.shrink(1);
                    paid = true;
                    break;
                }
            }
            if (!paid) {
                return;
            }
        }
        held.setDamageValue(Math.max(0, held.getDamageValue() - Math.round(held.getMaxDamage() * 0.40F)));
        NightfallWeaponItem.setJammed(held, false);
        NightfallWeaponItem.setHeat(held, 0.0F);
    }

    private static void handleExoPulse(ServerPlayerEntity player) {
        ItemStack chest = player.getItemBySlot(net.minecraft.inventory.EquipmentSlotType.CHEST);
        if (chest.isEmpty() || !(chest.getItem() instanceof com.theunseen.nightfall.armor.NightfallArmorItem)) {
            return;
        }
        com.theunseen.nightfall.armor.NightfallArmorItem armor = (com.theunseen.nightfall.armor.NightfallArmorItem) chest.getItem();
        if (armor.tier != 4) {
            return;
        }
        int energy = chest.getOrCreateTag().getInt("ExoEnergy");
        if (energy < 200) {
            return;
        }
        chest.getOrCreateTag().putInt("ExoEnergy", energy - 200);
        ServerWorld world = player.getLevel();
        List<LivingEntity> nearby = world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(7.0D),
                e -> e != player && e.isAlive() && HorrorEventHandler.isHorrorEntity(e));
        for (LivingEntity t : nearby) {
            t.knockback(1.6F, player.getX() - t.getX(), player.getZ() - t.getZ());
            t.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, true));
        }
        world.playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                ModSounds.GRENADE_EMP.get(), SoundCategory.PLAYERS, 1.5F, 0.9F);
    }

    private static ItemStack createAmmoStack(NightfallAmmoType type, int count) {
        if (count <= 0) {
            return ItemStack.EMPTY;
        }
        switch (type) {
            case STANDARD: return new ItemStack(ModItems.AMMO_STANDARD.get(), count);
            case ARMOR_PIERCING: return new ItemStack(ModItems.AMMO_ARMOR_PIERCING.get(), count);
            case ULTRAVIOLET: return new ItemStack(ModItems.AMMO_ULTRAVIOLET.get(), count);
            case SILVER: return new ItemStack(ModItems.AMMO_SILVER.get(), count);
            case ENERGY: return new ItemStack(ModItems.AMMO_ENERGY.get(), count);
            case EMP: return new ItemStack(ModItems.AMMO_EMP.get(), count);
            case ANTI_PARANORMAL: return new ItemStack(ModItems.AMMO_ANTI_PARANORMAL.get(), count);
            case VOID_ENERGY: return new ItemStack(ModItems.AMMO_VOID_ENERGY.get(), count);
            default: return ItemStack.EMPTY;
        }
    }

    private static ItemStack createAttachmentStack(NightfallAttachment att) {
        switch (att) {
            case SCOPE: return new ItemStack(ModItems.ATTACH_SCOPE.get());
            case REFLEX: return new ItemStack(ModItems.ATTACH_REFLEX.get());
            case SUPPRESSOR: return new ItemStack(ModItems.ATTACH_SUPPRESSOR.get());
            case FLASHLIGHT: return new ItemStack(ModItems.ATTACH_FLASHLIGHT.get());
            case LASER: return new ItemStack(ModItems.ATTACH_LASER.get());
            case EXTENDED_MAG: return new ItemStack(ModItems.ATTACH_EXTENDED_MAG.get());
            case ENERGY_MODULE: return new ItemStack(ModItems.ATTACH_ENERGY_MODULE.get());
            case ANTI_PARANORMAL_AMP: return new ItemStack(ModItems.ATTACH_ANTI_PARANORMAL_AMP.get());
            default: return ItemStack.EMPTY;
        }
    }
}
