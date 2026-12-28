package com.theunseen.client.gui.menu;

import com.theunseen.TheUnseenMod;
import com.theunseen.config.ModConfig;
import com.theunseen.mixin.client.DeathScreenAccessor;
import com.theunseen.mixin.client.IngameMenuScreenAccessor;
import com.theunseen.mixin.client.WorldLoadProgressScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.DirtMessageScreen;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorkingScreen;
import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.chunk.listener.TrackingChunkStatusListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Intercepts vanilla screens using EXACT class checks (==) at EventPriority.LOW
 * so screamer pause-blocking in ClientHorrorEvents runs first and recursion is impossible.
 * Uses compile-time verified Mixin @Accessor interfaces (zero brittle reflection).
 * Failsafe contract: on any unexpected error reading vanilla screen state, leaves the
 * original vanilla screen untouched instead of opening a potentially broken custom screen.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = TheUnseenMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class UnseenGuiEvents {

    private static boolean warnedPauseFallback = false;
    private static boolean warnedDeathFallback = false;
    private static boolean warnedLoadFallback = false;

    private UnseenGuiEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onGuiOpen(GuiOpenEvent event) {
        if (!ModConfig.isCustomMenusEnabled()) {
            return;
        }
        Screen gui = event.getGui();
        if (gui == null) {
            return;
        }
        Class<?> cls = gui.getClass();

        // EXACT class equality — never instanceof — prevents infinite swap recursion
        if (cls == MainMenuScreen.class) {
            event.setGui(new UnseenMainMenuScreen());
        } else if (cls == IngameMenuScreen.class) {
            if (!(gui instanceof IngameMenuScreenAccessor)) {
                if (!warnedPauseFallback) {
                    warnedPauseFallback = true;
                    TheUnseenMod.LOGGER.warn("IngameMenuScreenAccessor missing; keeping original vanilla pause screen.");
                }
                return;
            }
            try {
                boolean showPause = ((IngameMenuScreenAccessor) gui).theunseen$isShowPauseMenu();
                event.setGui(new UnseenPauseScreen(showPause));
            } catch (Throwable t) {
                if (!warnedPauseFallback) {
                    warnedPauseFallback = true;
                    TheUnseenMod.LOGGER.warn("Failed to inspect IngameMenuScreen; keeping original vanilla pause screen.", t);
                }
            }
        } else if (cls == DeathScreen.class) {
            if (!(gui instanceof DeathScreenAccessor)) {
                if (!warnedDeathFallback) {
                    warnedDeathFallback = true;
                    TheUnseenMod.LOGGER.warn("DeathScreenAccessor missing; keeping original vanilla death screen.");
                }
                return;
            }
            try {
                DeathScreenAccessor accessor = (DeathScreenAccessor) gui;
                ITextComponent cause = accessor.theunseen$getCauseOfDeath();
                boolean hardcore = accessor.theunseen$isHardcore();
                Minecraft mc = Minecraft.getInstance();
                if (!hardcore && mc != null && mc.level != null && mc.level.getLevelData() != null) {
                    hardcore = mc.level.getLevelData().isHardcore();
                }
                event.setGui(new UnseenDeathScreen(cause, hardcore));
            } catch (Throwable t) {
                if (!warnedDeathFallback) {
                    warnedDeathFallback = true;
                    TheUnseenMod.LOGGER.warn("Failed to inspect DeathScreen; keeping original vanilla death screen.", t);
                }
            }
        } else if (cls == WorldLoadProgressScreen.class) {
            if (!(gui instanceof WorldLoadProgressScreenAccessor)) {
                if (!warnedLoadFallback) {
                    warnedLoadFallback = true;
                    TheUnseenMod.LOGGER.warn("WorldLoadProgressScreenAccessor missing; keeping original vanilla load screen.");
                }
                return;
            }
            try {
                TrackingChunkStatusListener listener = ((WorldLoadProgressScreenAccessor) gui).theunseen$getProgressListener();
                if (listener == null) {
                    return;
                }
                event.setGui(new UnseenWorldLoadScreen(listener));
            } catch (Throwable t) {
                if (!warnedLoadFallback) {
                    warnedLoadFallback = true;
                    TheUnseenMod.LOGGER.warn("Failed to inspect WorldLoadProgressScreen; keeping original vanilla load screen.", t);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!ModConfig.isCustomMenusEnabled()) {
            return;
        }
        Screen gui = event.getGui();
        if (gui == null) {
            return;
        }
        Class<?> cls = gui.getClass();
        if (cls == DirtMessageScreen.class || cls == WorkingScreen.class) {
            AbstractGui.fill(event.getMatrixStack(), 0, 0, gui.width, gui.height, 0x4C160308);
            AbstractGui.fill(event.getMatrixStack(), 0, 0, gui.width, 2, 0xAA8A1A26);
            AbstractGui.fill(event.getMatrixStack(), 0, gui.height - 2, gui.width, gui.height, 0xAA8A1A26);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        if (mc.level != null
                || mc.screen == null
                || mc.screen instanceof WorldLoadProgressScreen
                || mc.screen instanceof DirtMessageScreen
                || mc.screen instanceof WorkingScreen
                || !ModConfig.isCustomMenusEnabled()) {
            MenuAudioController.stopAll(mc);
            return;
        }
        MenuAudioController.tick(mc, MenuBackdropRenderer.getCurrentEnvironment());
    }
}
