package com.theunseen.client.nightfall;

import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.gui.menu.UnseenMainMenuScreen;
import com.theunseen.entity.FrenziedEntity;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import com.theunseen.nightfall.weapon.NightfallWeaponServerHandler;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.util.List;

/**
 * Automated in-game visual & functional QA harness for Project NIGHTFALL 2.0.
 * 100% INERT unless JVM property -Dtheunseen.qaCapture=true is explicitly set.
 */
@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NightfallQaHarness {

    private static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("theunseen.qaCapture", "false"));
    private static final String[] WEAPON_IDS = {
            "nf9_guardian", "nf12_reaper", "nf74_hunter", "nf416_spectre", "nf90_phantom",
            "nf308_sentinel", "nf249_cerberus", "nfx01_oblivion", "nfx02_voidbreaker"
    };

    private static int stage = 0;
    private static int waitTicks = 0;
    private static int weaponIdx = 0;
    private static int shotAmmoBefore = -1;
    private static int shotAmmoAfter = -1;
    private static int ammoWhileReloading = -1;
    private static int ammoAfterReload = -1;
    private static float targetHpBefore = -1.0F;
    private static float targetHpAfter = -1.0F;
    private static File outDir;

    private NightfallQaHarness() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (outDir == null) {
            outDir = new File(mc.gameDirectory, "nightfall_qa_shots");
            outDir.mkdirs();
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        try {
            switch (stage) {
                case 0: // Create flat daytime world directly from main menu
                    if (mc.level != null && mc.player != null) {
                        stage = 1;
                        waitTicks = 30;
                        return;
                    }
                    if (mc.screen instanceof UnseenMainMenuScreen || mc.screen instanceof net.minecraft.client.gui.screen.MainMenuScreen) {
                        DynamicRegistries.Impl regs = DynamicRegistries.builtin();
                        DimensionGeneratorSettings dgs = DimensionGeneratorSettings.makeDefault(regs.registryOrThrow(net.minecraft.util.registry.Registry.DIMENSION_TYPE_REGISTRY),
                                regs.registryOrThrow(net.minecraft.util.registry.Registry.BIOME_REGISTRY),
                                regs.registryOrThrow(net.minecraft.util.registry.Registry.NOISE_GENERATOR_SETTINGS_REGISTRY));
                        WorldSettings ws = new WorldSettings("nightfall_qa", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), net.minecraft.util.datafix.codec.DatapackCodec.DEFAULT);
                        String worldFolder = "nightfall_qa_" + System.currentTimeMillis();
                        mc.createLevel(worldFolder, ws, regs, dgs);
                        TheUnseenMod.LOGGER.info("[NIGHTFALL_QA] Created test world: {}", worldFolder);
                        stage = 1;
                        waitTicks = 80;
                    }
                    break;
                case 1: // Wait for player & set daylight + disable auto-pause & tutorial toast
                    if (mc.player == null || mc.level == null) {
                        waitTicks = 20;
                        return;
                    }
                    mc.options.pauseOnLostFocus = false;
                    mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
                    mc.getTutorial().stop();
                    mc.setScreen(null);
                    mc.player.chat("/time set 6000");
                    mc.player.chat("/weather clear");
                    mc.player.chat("/gamerule doDaylightCycle false");
                    mc.player.chat("/gamerule doMobSpawning false");
                    mc.player.chat("/kill @e[type=!player]");
                    mc.player.chat("/fill ~-12 99 ~-12 ~12 99 ~12 minecraft:grass_block");
                    mc.player.chat("/fill ~-12 100 ~-12 ~12 108 ~12 minecraft:air");
                    mc.player.chat("/tp @s ~ 100 ~ 0 0");
                    mc.player.chat("/gamemode survival");
                    mc.player.xRot = 0.0F;
                    mc.player.yRot = 0.0F;
                    stage = 2;
                    waitTicks = 30;
                    break;
                case 2: // Give current weapon with full mag & select slot 0
                    if (weaponIdx >= WEAPON_IDS.length) {
                        stage = 10;
                        return;
                    }
                    mc.setScreen(null);
                    mc.player.chat("/kill @e[type=!player]");
                    mc.player.chat("/effect clear @s");
                    mc.player.chat("/clear @s");
                    mc.player.chat("/give @s theunseen:ammo_standard 64");
                    mc.player.chat("/give @s theunseen:ammo_armor_piercing 64");
                    mc.player.chat("/give @s theunseen:ammo_anti_paranormal 64");
                    mc.player.chat("/give @s theunseen:ammo_void_energy 64");
                    String wid = WEAPON_IDS[weaponIdx];
                    NightfallWeaponSpec sp = NightfallWeaponSpec.fromId(wid);
                    mc.player.chat("/give @s theunseen:" + wid + "{NfAmmo:" + sp.magCapacity + "} 1");
                    mc.options.setCameraType(PointOfView.FIRST_PERSON);
                    waitTicks = 20;
                    stage = 3;
                    break;
                case 3: // Ensure weapon is selected & clear chat wall cleanly
                    for (int i = 0; i < 9; i++) {
                        ItemStack s = mc.player.inventory.getItem(i);
                        if (!s.isEmpty() && s.getItem() instanceof NightfallWeaponItem) {
                            mc.player.inventory.selected = i;
                            break;
                        }
                    }
                    mc.gui.getChat().clearMessages(true);
                    mc.player.xRot = 0.0F;
                    mc.player.yRot = 0.0F;
                    stage = 4;
                    waitTicks = 18;
                    break;
                case 4: // Capture First-Person screenshot + run live shooting/reload check
                    mc.gui.getChat().clearMessages(true);
                    captureScreenshot(mc, "fp_" + WEAPON_IDS[weaponIdx] + ".png");
                    if (weaponIdx == 0 || weaponIdx == 2 || weaponIdx == 5 || weaponIdx == 8) {
                        mc.player.chat("/summon theunseen:frenzied ~ ~ ~8 {NoAI:1b,Invulnerable:0b}");
                        waitTicks = 10;
                        stage = 5;
                    } else {
                        mc.options.setCameraType(PointOfView.THIRD_PERSON_FRONT);
                        waitTicks = 10;
                        stage = 9;
                    }
                    break;
                case 5: // Record before-fire ammo & target HP, then fire straight ahead!
                    mc.player.xRot = 0.0F;
                    mc.player.yRot = 0.0F;
                    ItemStack curW = mc.player.getMainHandItem();
                    shotAmmoBefore = NightfallWeaponItem.getAmmo(curW);
                    List<FrenziedEntity> mobs = mc.level.getEntitiesOfClass(FrenziedEntity.class, mc.player.getBoundingBox().inflate(20.0D));
                    targetHpBefore = mobs.isEmpty() ? -1.0F : mobs.get(0).getHealth();
                    ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_FIRE, ""));
                    waitTicks = 10;
                    stage = 6;
                    break;
                case 6: // Check ammo decreased + start reload
                    shotAmmoAfter = NightfallWeaponItem.getAmmo(mc.player.getMainHandItem());
                    List<FrenziedEntity> mobs2 = mc.level.getEntitiesOfClass(FrenziedEntity.class, mc.player.getBoundingBox().inflate(20.0D));
                    targetHpAfter = mobs2.isEmpty() ? -1.0F : mobs2.get(0).getHealth();
                    ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_RELOAD, ""));
                    waitTicks = 5;
                    stage = 7;
                    break;
                case 7: // Capture reload animation screenshot + attempt blocked shot during reload
                    mc.gui.getChat().clearMessages(true);
                    captureScreenshot(mc, "reload_" + WEAPON_IDS[weaponIdx] + ".png");
                    ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_FIRE, ""));
                    ammoWhileReloading = NightfallWeaponItem.getAmmo(mc.player.getMainHandItem());
                    waitTicks = 65;
                    stage = 8;
                    break;
                case 8: // Verify reload completed & print result
                    ammoAfterReload = NightfallWeaponItem.getAmmo(mc.player.getMainHandItem());
                    TheUnseenMod.LOGGER.info(
                            "[NIGHTFALL_QA] WEAPON={} ammoBefore={} ammoAfterShot={} ammoDuringReload={} ammoAfterReload={} hpBefore={} hpAfter={} serverReloadBlocked={}",
                            WEAPON_IDS[weaponIdx], shotAmmoBefore, shotAmmoAfter, ammoWhileReloading, ammoAfterReload,
                            targetHpBefore, targetHpAfter, (ammoWhileReloading == shotAmmoAfter));
                    mc.options.setCameraType(PointOfView.THIRD_PERSON_FRONT);
                    waitTicks = 10;
                    stage = 9;
                    break;
                case 9: // Capture Third-Person front screenshot (shows full weapon + both arms!)
                    mc.gui.getChat().clearMessages(true);
                    captureScreenshot(mc, "tp_" + WEAPON_IDS[weaponIdx] + ".png");
                    mc.options.setCameraType(PointOfView.FIRST_PERSON);
                    weaponIdx++;
                    stage = 2;
                    waitTicks = 8;
                    break;
                case 10: // Open Workbench screen with last weapon & capture screenshot
                    mc.setScreen(new NightfallWorkbenchScreen());
                    stage = 11;
                    waitTicks = 16;
                    break;
                case 11:
                    captureScreenshot(mc, "workbench_preview.png");
                    mc.setScreen(null);
                    TheUnseenMod.LOGGER.info("[NIGHTFALL_QA] ALL_CAPTURES_DONE dir={}", outDir.getAbsolutePath());
                    mc.stop();
                    stage = 99;
                    break;
                default:
                    break;
            }
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.error("[NIGHTFALL_QA] ERROR in stage " + stage, t);
            mc.stop();
            stage = 99;
        }
    }

    private static void captureScreenshot(Minecraft mc, String filename) {
        try {
            Framebuffer fb = mc.getMainRenderTarget();
            int w = fb.width;
            int h = fb.height;
            NativeImage img = new NativeImage(w, h, false);
            RenderSystem.bindTexture(fb.getColorTextureId());
            img.downloadTexture(0, true);
            img.flipY();
            File f = new File(outDir, filename);
            img.writeToFile(f);
            img.close();
            TheUnseenMod.LOGGER.info("[NIGHTFALL_QA] SAVED {}", f.getName());
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.error("[NIGHTFALL_QA] Failed saving " + filename, t);
        }
    }
}
