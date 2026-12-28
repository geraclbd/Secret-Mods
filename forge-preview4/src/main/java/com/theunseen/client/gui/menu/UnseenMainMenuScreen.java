package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.gui.UnseenConfigScreen;
import com.theunseen.config.ModConfig;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.AccessibilityScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.LanguageScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.WinGameScreen;
import net.minecraft.client.gui.screen.WorldSelectionScreen;
import net.minecraft.client.gui.toasts.SystemToast;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.realms.RealmsBridgeScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;
import net.minecraft.world.storage.SaveFormat;
import net.minecraft.world.storage.WorldSummary;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.NotificationModUpdateScreen;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.client.gui.screen.ModListScreen;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.List;
import java.util.Random;

/**
 * Full cinematic horror redesign of the Minecraft Main Menu for The Unseen: 20 Days (v1.1.0).
 * Preserves ALL vanilla & Forge functionality: Continue, Singleplayer, Multiplayer, Realms,
 * Demo Mode (Play/Reset), Mods (+ Forge update notification badge), Horror Config, Options,
 * Language, Accessibility, clickable Mojang copyright credits, Quit Game, and 5 environments.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenMainMenuScreen extends MainMenuScreen {

    private static final long FADE_IN_MS = 650L;
    private static final String COPYRIGHT_TEXT = "Copyright Mojang AB. Do not distribute!";
    private static final String[] WHISPER_KEYS = {
            "gui.theunseen.menu.whisper.1",
            "gui.theunseen.menu.whisper.2",
            "gui.theunseen.menu.whisper.3",
            "gui.theunseen.menu.whisper.4",
            "gui.theunseen.menu.whisper.5",
            "gui.theunseen.menu.whisper.6"
    };
    private static final Random RNG = new Random();
    private static boolean envInitialized = false;

    @Nullable
    private String latestWorldId = null;
    @Nullable
    private String latestWorldName = null;
    private int validWorldsFound = 0;

    private long openedTimeMs = 0L;
    private int logoDrawX = 0;
    private int logoDrawY = 0;
    private int logoDrawW = 240;
    private int logoDrawH = 60;
    private int whisperY = 0;
    private int whisperX = 0;
    private boolean whisperCentered = false;
    private boolean wideLayout = true;

    private int copyrightX = 0;
    private int copyrightY = 0;
    private int copyrightW = 0;
    private boolean showFooterLeft = true;

    private ITextComponent cachedWhisper = StringTextComponent.EMPTY;
    private ITextComponent cachedFooterLeft = StringTextComponent.EMPTY;
    private ITextComponent cachedFooterRight = StringTextComponent.EMPTY;
    private ITextComponent cachedNoWorldTip = StringTextComponent.EMPTY;
    private UnseenMenuButton envSwitchButton = null;
    private UnseenMenuButton continueButton = null;
    @Nullable
    private UnseenMenuButton resetDemoBtn = null;
    @Nullable
    private NotificationModUpdateScreen modUpdateNotif = null;
    private int whisperIndex = 0;
    private long nextWhisperMs = 0L;
    private boolean loggedOpen = false;

    public UnseenMainMenuScreen() {
        super(false);
    }

    @Override
    protected void init() {
        // NOTE: Do NOT call super.init() so vanilla panorama & widgets are never added.
        this.buttons.clear();
        this.children.clear();
        this.resetDemoBtn = null;
        this.modUpdateNotif = null;

        if (!envInitialized) {
            MenuEnvironment initial = MenuEnvironment.fromConfigName(ModConfig.getDefaultMenuEnvironment());
            if ("AUTO".equalsIgnoreCase(ModConfig.getDefaultMenuEnvironment())) {
                int stage = com.theunseen.client.FieldDisplay.stage();
                if (stage == 0) initial = MenuEnvironment.ASHEN_WOODS;
                else if (stage >= 4) initial = MenuEnvironment.EYE_ABYSS;
                else if (stage == 3) initial = MenuEnvironment.NIGHTMARE_SANCTUM;
                else if (stage == 2) initial = MenuEnvironment.BLOOD_MOON_RUINS;
                else if (stage == 1) initial = MenuEnvironment.CURSED_CATHEDRAL;
            }
            MenuBackdropRenderer.setEnvironment(initial, true);
            envInitialized = true;
        }
        MenuBackdropRenderer.preloadMenuTextures(this.minecraft);

        if (this.openedTimeMs == 0L) {
            this.openedTimeMs = System.currentTimeMillis();
        }
        this.whisperIndex = RNG.nextInt(WHISPER_KEYS.length);
        this.cachedWhisper = new TranslationTextComponent(WHISPER_KEYS[this.whisperIndex]);
        this.nextWhisperMs = System.currentTimeMillis() + 14000L;
        this.cachedNoWorldTip = new TranslationTextComponent("gui.theunseen.menu.continue_none");
        String modVersion = ModList.get().getModContainerById(TheUnseenMod.MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("1.1.0");
        this.cachedFooterLeft = new StringTextComponent("The Unseen v" + modVersion + " • " + ModList.get().size() + " mods");
        this.cachedFooterRight = new StringTextComponent(COPYRIGHT_TEXT);
        this.copyrightW = this.font.width(COPYRIGHT_TEXT);
        int footerLeftW = this.font.width(this.cachedFooterLeft);
        this.showFooterLeft = (this.width >= 10 + footerLeftW + 12 + this.copyrightW + 10);
        this.copyrightX = this.showFooterLeft
                ? (this.width - this.copyrightW - 10)
                : Math.max(4, (this.width - this.copyrightW) / 2);
        this.copyrightY = this.height - 11;

        boolean isDemo = this.minecraft != null && this.minecraft.isDemo();
        boolean demoWorldExists = isDemo && checkDemoWorldPresence();
        if (!isDemo) {
            scanLatestWorld();
        }

        this.wideLayout = (this.width >= 420 && this.height >= 260);
        boolean canContinue = !isDemo && (this.latestWorldId != null && !this.latestWorldId.isEmpty());
        String continueSubtitle = canContinue ? truncate(this.latestWorldName, 26) : null;

        UnseenMenuButton modsBtn;
        if (this.wideLayout) {
            int marginX = Math.max(24, Math.min(48, this.width / 16));
            int btnW = Math.min(212, Math.max(168, (int) (this.width * 0.31F)));
            int halfW = (btnW - 6) / 2;
            int rightHalfW = btnW - halfW - 6;
            boolean compactWide = this.height < 300;
            int btnH = compactWide ? 20 : 22;
            int primaryH = compactWide ? 24 : 28;
            int gap = compactWide ? 4 : 5;

            int stackHeight = primaryH + (btnH + gap) * 5;
            int maxLogoW = Math.min(264, Math.max(176, (int) (this.width * (compactWide ? 0.38F : 0.44F))));
            this.logoDrawW = maxLogoW;
            this.logoDrawH = Math.round(maxLogoW * 0.25F);

            int totalBlockH = this.logoDrawH + 10 + stackHeight;
            int topY = Math.max(12, (this.height - totalBlockH - 16) / 2);
            this.logoDrawX = marginX - 6;
            this.logoDrawY = topY;

            int y = topY + this.logoDrawH + (compactWide ? 6 : 8);
            this.whisperX = marginX + 2;
            this.whisperY = compactWide ? -999 : (y - 10);
            this.whisperCentered = false;
            y += compactWide ? 2 : 4;

            if (isDemo) {
                this.continueButton = this.addButton(new UnseenMenuButton(
                        marginX, y, btnW, primaryH,
                        new TranslationTextComponent("menu.playdemo"),
                        UnseenMenuButton.StyleVariant.PRIMARY,
                        btn -> launchDemoWorld(demoWorldExists)
                ));
                y += primaryH + gap;

                this.resetDemoBtn = this.addButton(new UnseenMenuButton(
                        marginX, y, btnW, btnH,
                        new TranslationTextComponent("menu.resetdemo"),
                        UnseenMenuButton.StyleVariant.DANGER,
                        btn -> confirmResetDemo()
                ));
                this.resetDemoBtn.active = demoWorldExists;
                y += btnH + gap;
            } else {
                this.continueButton = this.addButton(new UnseenMenuButton(
                        marginX, y, btnW, primaryH,
                        new TranslationTextComponent("gui.theunseen.menu.continue"),
                        continueSubtitle,
                        UnseenMenuButton.StyleVariant.PRIMARY,
                        btn -> launchLatestWorld()
                ));
                this.continueButton.active = canContinue;
                y += primaryH + gap;

                this.addButton(new UnseenMenuButton(
                        marginX, y, btnW, btnH,
                        new TranslationTextComponent("gui.theunseen.menu.singleplayer"),
                        UnseenMenuButton.StyleVariant.NORMAL,
                        btn -> this.minecraft.setScreen(new WorldSelectionScreen(this))
                ));
                y += btnH + gap;
            }

            // Row 3: Multiplayer | Realms
            UnseenMenuButton multiBtn = this.addButton(new UnseenMenuButton(
                    marginX, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.multiplayer"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new MultiplayerScreen(this))
            ));
            multiBtn.active = !isDemo && this.minecraft != null && this.minecraft.allowsMultiplayer();
            UnseenMenuButton realmsBtn = this.addButton(new UnseenMenuButton(
                    marginX + halfW + 6, y, rightHalfW, btnH,
                    new TranslationTextComponent("menu.online"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> openRealms()
            ));
            realmsBtn.active = !isDemo;
            y += btnH + gap;

            // Row 4: Mods (with Forge update check dot) | Horror Config
            modsBtn = this.addButton(new UnseenMenuButton(
                    marginX, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.mods"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new ModListScreen(this))
            ));
            this.addButton(new UnseenMenuButton(
                    marginX + halfW + 6, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.horror_config"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new UnseenConfigScreen(this))
            ));
            y += btnH + gap;

            // Row 5: Options | Language
            this.addButton(new UnseenMenuButton(
                    marginX, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.options"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))
            ));
            this.addButton(new UnseenMenuButton(
                    marginX + halfW + 6, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.language"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new LanguageScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))
            ));
            y += btnH + gap;

            // Row 6: Accessibility | Quit Game
            this.addButton(new UnseenMenuButton(
                    marginX, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.accessibility"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new AccessibilityScreen(this, this.minecraft.options))
            ));
            this.addButton(new UnseenMenuButton(
                    marginX + halfW + 6, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.quit"),
                    UnseenMenuButton.StyleVariant.DANGER,
                    btn -> this.minecraft.stop()
            ));

            // Top-right environment switcher pill sized dynamically to localized label width
            ITextComponent envLabel = buildEnvLabel(MenuBackdropRenderer.getCurrentEnvironment());
            int envW = Math.min(Math.max(122, this.font.width(envLabel) + 18), Math.max(132, this.width / 2 - 20));
            this.envSwitchButton = this.addButton(new UnseenMenuButton(
                    this.width - envW - 14, 14, envW, 18,
                    envLabel,
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> cycleEnvironment()
            ));
        } else {
            // Compact centered stack for small resolutions (e.g. 320x240, high GUI scale)
            int btnW = Math.min(204, Math.max(148, this.width - 24));
            int cx = (this.width - btnW) / 2;
            int halfW = (btnW - 4) / 2;
            int rightHalfW = btnW - halfW - 4;
            int btnH = 18;
            int gap = 3;

            this.logoDrawW = Math.min(200, Math.max(136, this.width - 28));
            this.logoDrawH = Math.round(this.logoDrawW * 0.25F);
            int primaryH = 22;
            int stackH = primaryH + gap + (btnH + gap) * 5;
            int topY = Math.max(6, (this.height - (this.logoDrawH + 6 + stackH + 14)) / 2);

            this.logoDrawX = (this.width - this.logoDrawW) / 2;
            this.logoDrawY = topY;
            this.whisperCentered = true;
            this.whisperX = this.width / 2;
            this.whisperY = -999;

            int y = topY + this.logoDrawH + 4;
            if (isDemo) {
                this.continueButton = this.addButton(new UnseenMenuButton(
                        cx, y, btnW, primaryH,
                        new TranslationTextComponent("menu.playdemo"),
                        UnseenMenuButton.StyleVariant.COMPACT,
                        btn -> launchDemoWorld(demoWorldExists)
                ));
            } else {
                this.continueButton = this.addButton(new UnseenMenuButton(
                        cx, y, btnW, primaryH,
                        new TranslationTextComponent("gui.theunseen.menu.continue"),
                        UnseenMenuButton.StyleVariant.COMPACT,
                        btn -> launchLatestWorld()
                ));
                this.continueButton.active = canContinue;
            }
            y += primaryH + gap;

            if (isDemo) {
                this.resetDemoBtn = this.addButton(new UnseenMenuButton(
                        cx, y, btnW, btnH,
                        new TranslationTextComponent("menu.resetdemo"),
                        UnseenMenuButton.StyleVariant.DANGER,
                        btn -> confirmResetDemo()
                ));
                this.resetDemoBtn.active = demoWorldExists;
            } else {
                this.addButton(new UnseenMenuButton(
                        cx, y, btnW, btnH,
                        new TranslationTextComponent("gui.theunseen.menu.singleplayer"),
                        UnseenMenuButton.StyleVariant.COMPACT,
                        btn -> this.minecraft.setScreen(new WorldSelectionScreen(this))
                ));
            }
            y += btnH + gap;

            UnseenMenuButton multiBtn = this.addButton(new UnseenMenuButton(
                    cx, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.multiplayer"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new MultiplayerScreen(this))
            ));
            multiBtn.active = !isDemo && this.minecraft != null && this.minecraft.allowsMultiplayer();
            UnseenMenuButton realmsBtn = this.addButton(new UnseenMenuButton(
                    cx + halfW + 4, y, rightHalfW, btnH,
                    new TranslationTextComponent("menu.online"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> openRealms()
            ));
            realmsBtn.active = !isDemo;
            y += btnH + gap;

            modsBtn = this.addButton(new UnseenMenuButton(
                    cx, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.mods"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new ModListScreen(this))
            ));
            this.addButton(new UnseenMenuButton(
                    cx + halfW + 4, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.horror_config"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new UnseenConfigScreen(this))
            ));
            y += btnH + gap;

            this.addButton(new UnseenMenuButton(
                    cx, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.options"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))
            ));
            this.addButton(new UnseenMenuButton(
                    cx + halfW + 4, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.language"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> this.minecraft.setScreen(new LanguageScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))
            ));
            y += btnH + gap;

            this.addButton(new UnseenMenuButton(
                    cx, y, halfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.env_short"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> cycleEnvironment()
            ));
            this.envSwitchButton = null;
            this.addButton(new UnseenMenuButton(
                    cx + halfW + 4, y, rightHalfW, btnH,
                    new TranslationTextComponent("gui.theunseen.menu.quit"),
                    UnseenMenuButton.StyleVariant.DANGER,
                    btn -> this.minecraft.stop()
            ));
        }

        try {
            this.modUpdateNotif = NotificationModUpdateScreen.init(this, modsBtn);
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.warn("Could not initialize Forge mod update notification badge.", t);
        }

        if (!this.loggedOpen) {
            this.loggedOpen = true;
            TheUnseenMod.LOGGER.info(
                    "Opened The Unseen cinematic main menu (environment={}, worldsFound={}, size={}x{})",
                    MenuBackdropRenderer.getCurrentEnvironment().name(),
                    this.validWorldsFound,
                    this.width,
                    this.height
            );
        }
    }

    private void openRealms() {
        if (this.minecraft == null) {
            return;
        }
        try {
            new RealmsBridgeScreen().switchToRealms(this);
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.warn("Failed to open Realms screen.", t);
        }
    }

    private boolean checkDemoWorldPresence() {
        if (this.minecraft == null || this.minecraft.getLevelSource() == null) {
            return false;
        }
        try (SaveFormat.LevelSave save = this.minecraft.getLevelSource().createAccess("Demo_World")) {
            return save.getSummary() != null;
        } catch (IOException ex) {
            SystemToast.onWorldAccessFailure(this.minecraft, "Demo_World");
            TheUnseenMod.LOGGER.warn("Failed to access demo world", ex);
            return false;
        }
    }

    private void launchDemoWorld(boolean exists) {
        if (this.minecraft == null) {
            return;
        }
        MenuAudioController.stopAll(this.minecraft);
        if (exists) {
            this.minecraft.loadLevel("Demo_World");
        } else {
            DynamicRegistries.Impl registries = DynamicRegistries.builtin();
            this.minecraft.createLevel(
                    "Demo_World",
                    MinecraftServer.DEMO_SETTINGS,
                    registries,
                    DimensionGeneratorSettings.demoSettings(registries)
            );
        }
    }

    private void confirmResetDemo() {
        if (this.minecraft == null) {
            return;
        }
        ConfirmScreen confirm = new ConfirmScreen(
                confirmed -> {
                    if (confirmed && this.minecraft.getLevelSource() != null) {
                        try (SaveFormat.LevelSave save = this.minecraft.getLevelSource().createAccess("Demo_World")) {
                            save.deleteLevel();
                        } catch (IOException ex) {
                            SystemToast.onWorldDeleteFailure(this.minecraft, "Demo_World");
                            TheUnseenMod.LOGGER.warn("Failed to delete demo world", ex);
                        }
                        if (this.resetDemoBtn != null) {
                            this.resetDemoBtn.active = checkDemoWorldPresence();
                        }
                    }
                    this.minecraft.setScreen(this);
                },
                new TranslationTextComponent("selectWorld.deleteQuestion"),
                new TranslationTextComponent("selectWorld.deleteWarning", MinecraftServer.DEMO_SETTINGS.levelName()),
                new TranslationTextComponent("selectWorld.deleteButton"),
                new TranslationTextComponent("gui.cancel")
        );
        this.minecraft.setScreen(confirm);
    }

    private void scanLatestWorld() {
        this.latestWorldId = null;
        this.latestWorldName = null;
        this.validWorldsFound = 0;
        if (this.minecraft == null || this.minecraft.getLevelSource() == null) {
            return;
        }
        try {
            List<WorldSummary> summaries = this.minecraft.getLevelSource().getLevelList();
            if (summaries == null || summaries.isEmpty()) {
                return;
            }
            WorldSummary best = null;
            for (int i = 0; i < summaries.size(); i++) {
                WorldSummary ws = summaries.get(i);
                if (ws == null || ws.isLocked() || ws.isRequiresConversion()) {
                    continue;
                }
                String id = ws.getLevelId();
                if (id == null || id.trim().isEmpty()) {
                    continue;
                }
                this.validWorldsFound++;
                if (best == null || ws.getLastPlayed() > best.getLastPlayed()) {
                    best = ws;
                }
            }
            if (best != null) {
                this.latestWorldId = best.getLevelId();
                this.latestWorldName = best.getLevelName();
            }
        } catch (AnvilConverterException ex) {
            TheUnseenMod.LOGGER.warn("Could not list singleplayer worlds for Continue button: {}", ex.getMessage());
        } catch (Throwable t) {
            TheUnseenMod.LOGGER.warn("Unexpected error scanning worlds for Continue button", t);
        }
    }

    private void launchLatestWorld() {
        if (this.minecraft == null || this.latestWorldId == null || this.latestWorldId.isEmpty()) {
            return;
        }
        if (this.minecraft.getLevelSource().levelExists(this.latestWorldId)) {
            MenuAudioController.stopAll(this.minecraft);
            this.minecraft.loadLevel(this.latestWorldId);
        } else {
            scanLatestWorld();
            if (this.continueButton != null) {
                this.continueButton.active = false;
            }
        }
    }

    private void cycleEnvironment() {
        MenuEnvironment next = MenuBackdropRenderer.getCurrentEnvironment().next();
        MenuBackdropRenderer.setEnvironment(next, false);
        ModConfig.setDefaultMenuEnvironment(next.name());
        MenuAudioController.playEnvironmentSwitchSound(this.minecraft);
        if (this.envSwitchButton != null) {
            ITextComponent nextLabel = buildEnvLabel(next);
            int envW = Math.min(Math.max(122, this.font.width(nextLabel) + 18), Math.max(132, this.width / 2 - 20));
            this.envSwitchButton.setWidth(envW);
            this.envSwitchButton.x = this.width - envW - 14;
            this.envSwitchButton.setMessage(nextLabel);
        }
    }

    private static ITextComponent buildEnvLabel(MenuEnvironment env) {
        return new TranslationTextComponent("gui.theunseen.menu.env_prefix")
                .append(new StringTextComponent(" "))
                .append(new TranslationTextComponent(env.getTranslationKey()));
    }

    private static String truncate(@Nullable String s, int maxLen) {
        if (s == null) {
            return "";
        }
        String trimmed = s.trim();
        if (trimmed.length() <= maxLen) {
            return trimmed;
        }
        return trimmed.substring(0, Math.max(1, maxLen - 3)) + "...";
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (now >= this.nextWhisperMs) {
            this.whisperIndex = (this.whisperIndex + 1 + RNG.nextInt(WHISPER_KEYS.length - 1)) % WHISPER_KEYS.length;
            this.cachedWhisper = new TranslationTextComponent(WHISPER_KEYS[this.whisperIndex]);
            this.nextWhisperMs = now + 14000L;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (this.height >= 200
                && mouseX >= this.copyrightX && mouseX <= this.copyrightX + this.copyrightW
                && mouseY >= this.copyrightY - 1 && mouseY <= this.height) {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new WinGameScreen(false, () -> this.minecraft.setScreen(this)));
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        long now = System.currentTimeMillis();
        float fadeIn = MathHelper.clamp((now - this.openedTimeMs) / (float) FADE_IN_MS, 0.0F, 1.0F);

        MenuBackdropRenderer.renderMainBackdrop(this.minecraft, ms, this.width, this.height, mouseX, mouseY, 1.0F);

        if (this.wideLayout) {
            int fadeW = Math.min(this.width, Math.max(260, (int) (this.width * 0.42F)));
            drawHorizontalGradient(ms, 0, 0, fadeW, this.height, 0xC4050307, 0x00050307);
        }

        float breatheY = (float) Math.sin((now % 3600000L) * 0.0014D) * 1.5F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MenuBackdropRenderer.TITLE_LOGO);
        AbstractGui.blit(
                ms,
                this.logoDrawX,
                Math.round(this.logoDrawY + breatheY),
                0.0F,
                0.0F,
                this.logoDrawW,
                this.logoDrawH,
                this.logoDrawW,
                this.logoDrawH
        );
        RenderSystem.disableBlend();

        if (this.whisperY >= 0) {
            if (this.whisperCentered) {
                AbstractGui.drawCenteredString(ms, this.font, this.cachedWhisper, this.whisperX, this.whisperY, 0xB89E8E94);
            } else {
                this.font.drawShadow(ms, this.cachedWhisper, this.whisperX, this.whisperY, 0xB8A69298);
            }
        }

        for (int i = 0; i < this.buttons.size(); i++) {
            this.buttons.get(i).render(ms, mouseX, mouseY, partialTicks);
        }

        if (this.modUpdateNotif != null) {
            this.modUpdateNotif.render(ms, mouseX, mouseY, partialTicks);
        }

        if (this.continueButton != null && !this.continueButton.active && this.continueButton.isHovered()
                && (this.minecraft == null || !this.minecraft.isDemo())) {
            this.renderTooltip(ms, this.cachedNoWorldTip, mouseX, mouseY);
        }

        if (this.height >= 200) {
            int fy = this.height - 11;
            if (this.showFooterLeft) {
                this.font.drawShadow(ms, this.cachedFooterLeft, 10, fy, 0x80948890);
            }
            int copyColor = (mouseX >= this.copyrightX && mouseX <= this.copyrightX + this.copyrightW
                    && mouseY >= this.copyrightY - 1 && mouseY <= this.height) ? 0xFFE6C8CC : 0x80948890;
            this.font.drawShadow(ms, this.cachedFooterRight, this.copyrightX, fy, copyColor);
        }

        if (fadeIn < 0.995F) {
            int curtainAlpha = MathHelper.clamp(Math.round((1.0F - fadeIn) * 255.0F), 0, 255);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            AbstractGui.fill(ms, 0, 0, this.width, this.height, (curtainAlpha << 24) | 0x030205);
            RenderSystem.disableBlend();
        }
    }

    private static void drawHorizontalGradient(MatrixStack ms, int x0, int y0, int x1, int y1,
                                               int leftColor, int rightColor) {
        float la = ((leftColor >>> 24) & 0xFF) / 255.0F;
        float lr = ((leftColor >>> 16) & 0xFF) / 255.0F;
        float lg = ((leftColor >>> 8) & 0xFF) / 255.0F;
        float lb = (leftColor & 0xFF) / 255.0F;

        float ra = ((rightColor >>> 24) & 0xFF) / 255.0F;
        float rr = ((rightColor >>> 16) & 0xFF) / 255.0F;
        float rg = ((rightColor >>> 8) & 0xFF) / 255.0F;
        float rb = (rightColor & 0xFF) / 255.0F;

        Matrix4f m = ms.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buf.vertex(m, x1, y0, 0.0F).color(rr, rg, rb, ra).endVertex();
        buf.vertex(m, x0, y0, 0.0F).color(lr, lg, lb, la).endVertex();
        buf.vertex(m, x0, y1, 0.0F).color(lr, lg, lb, la).endVertex();
        buf.vertex(m, x1, y1, 0.0F).color(rr, rg, rb, ra).endVertex();
        tess.end();
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}
