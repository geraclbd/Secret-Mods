package com.theunseen.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.client.gui.menu.MenuBackdropRenderer;
import com.theunseen.config.ModConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.client.gui.widget.Slider;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
public class UnseenConfigScreen extends Screen {

    @Nullable
    private final Screen parent;

    private int currentPage = 0;

    private boolean jumpscareOverlays;
    private boolean blockPauseDuringScreamer;
    private boolean windowTitleHijack;
    private boolean allowWorldInteractions;
    private boolean dailyFrenzied;
    private boolean cinematicSequences;
    private boolean photosensitivitySafeMode;
    private boolean disablePostShaders;
    private boolean enableCustomMenus;
    private boolean disableMenuFlicker;
    private boolean enableVoicechat;
    private boolean disableCameraShake;
    private boolean disableVisualDistortions;
    private String difficultyPreset = "STANDARD";
    private String nfVfxLevel = "FULL";
    private String nfCrosshairStyle = "DYNAMIC";
    private boolean fastMode;
    private double jumpscareVolume;
    private double ambientVolume;
    private double horrorIntensity;
    private double eventFrequency;
    private int nightmareDayInterval;
    private int maxHorrorsPerPlayer;

    private ITextComponent cachedTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedSafetyWarning = StringTextComponent.EMPTY;
    private ITextComponent cachedStreamerHint = StringTextComponent.EMPTY;

    public UnseenConfigScreen(@Nullable Screen parent) {
        super(new TranslationTextComponent("gui.theunseen.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.jumpscareOverlays = ModConfig.isJumpscareOverlaysEnabled();
        this.blockPauseDuringScreamer = ModConfig.isBlockPauseDuringScreamerEnabled();
        this.windowTitleHijack = ModConfig.isWindowTitleHijackEnabled();
        this.allowWorldInteractions = ModConfig.isWorldInteractionsAllowed();
        this.dailyFrenzied = ModConfig.isDailyFrenziedEnabled();
        this.cinematicSequences = ModConfig.isCinematicSequencesEnabled();
        this.photosensitivitySafeMode = ModConfig.isPhotosensitivitySafeMode();
        this.disablePostShaders = ModConfig.isPostShadersDisabled();
        this.enableCustomMenus = ModConfig.isCustomMenusEnabled();
        this.disableMenuFlicker = ModConfig.isMenuFlickerRawDisabled();
        this.enableVoicechat = ModConfig.isVoicechatIntegrationEnabled();
        this.disableCameraShake = ModConfig.isCameraShakeRawDisabled();
        this.disableVisualDistortions = ModConfig.isVisualDistortionsRawDisabled();
        this.difficultyPreset = ModConfig.getHorrorDifficultyPreset();
        this.nfVfxLevel = ModConfig.getNightfallVfxLevel();
        this.nfCrosshairStyle = ModConfig.getNightfallCrosshairStyle();
        this.fastMode = ModConfig.isFastMode();
        this.jumpscareVolume = ModConfig.getJumpscareVolume();
        this.ambientVolume = ModConfig.getAmbientVolume();
        this.horrorIntensity = ModConfig.getHorrorIntensity();
        this.eventFrequency = ModConfig.getEventFrequencyMultiplier();
        this.nightmareDayInterval = ModConfig.getNightmareDayInterval();
        this.maxHorrorsPerPlayer = ModConfig.getMaxHorrorsPerPlayer();
        this.cachedTitle = this.title.copy().withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
        this.cachedSafetyWarning = new TranslationTextComponent("gui.theunseen.config.safety_warning").withStyle(TextFormatting.YELLOW);
        this.cachedStreamerHint = new TranslationTextComponent("gui.theunseen.config.streamer_hint").withStyle(TextFormatting.GRAY);
        buildWidgets();
    }

    private void buildWidgets() {
        this.buttons.clear();
        this.children.clear();

        int colW = Math.min(195, Math.max(138, (this.width - 24) / 2));
        int gap = Math.min(14, Math.max(6, this.width - colW * 2 - 12));
        int leftX = (this.width / 2) - colW - (gap / 2);
        int rightX = (this.width / 2) + (gap / 2);

        // Page switcher tabs
        int tabY = this.height < 260 ? 36 : 44;
        this.addButton(new Button(leftX, tabY, colW, 20,
                new TranslationTextComponent("gui.theunseen.config.page_gameplay")
                        .withStyle(this.currentPage == 0 ? TextFormatting.GOLD : TextFormatting.GRAY),
                btn -> {
                    this.currentPage = 0;
                    buildWidgets();
                }));

        this.addButton(new Button(rightX, tabY, colW, 20,
                new TranslationTextComponent("gui.theunseen.config.page_visuals")
                        .withStyle(this.currentPage == 1 ? TextFormatting.GOLD : TextFormatting.GRAY),
                btn -> {
                    this.currentPage = 1;
                    buildWidgets();
                }));

        int startY = this.height < 260 ? 60 : 72;
        int rowH = this.height < 260 ? 22 : 24;

        if (this.currentPage == 0) {
            // Left column: core gameplay toggles
            this.addButton(new Button(leftX, startY, colW, 20,
                    toggleLabel("gui.theunseen.config.jumpscare_overlays", this.jumpscareOverlays),
                    btn -> {
                        this.jumpscareOverlays = !this.jumpscareOverlays;
                        btn.setMessage(toggleLabel("gui.theunseen.config.jumpscare_overlays", this.jumpscareOverlays));
                    }));

            this.addButton(new Button(leftX, startY + rowH, colW, 20,
                    toggleLabel("gui.theunseen.config.block_pause_screamer", this.blockPauseDuringScreamer),
                    btn -> {
                        this.blockPauseDuringScreamer = !this.blockPauseDuringScreamer;
                        btn.setMessage(toggleLabel("gui.theunseen.config.block_pause_screamer", this.blockPauseDuringScreamer));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 2, colW, 20,
                    toggleLabel("gui.theunseen.config.window_title", this.windowTitleHijack),
                    btn -> {
                        this.windowTitleHijack = !this.windowTitleHijack;
                        btn.setMessage(toggleLabel("gui.theunseen.config.window_title", this.windowTitleHijack));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 3, colW, 20,
                    toggleLabel("gui.theunseen.config.world_interactions", this.allowWorldInteractions),
                    btn -> {
                        this.allowWorldInteractions = !this.allowWorldInteractions;
                        btn.setMessage(toggleLabel("gui.theunseen.config.world_interactions", this.allowWorldInteractions));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 4, colW, 20,
                    toggleLabel("gui.theunseen.config.daily_frenzied", this.dailyFrenzied),
                    btn -> {
                        this.dailyFrenzied = !this.dailyFrenzied;
                        btn.setMessage(toggleLabel("gui.theunseen.config.daily_frenzied", this.dailyFrenzied));
                    }));

            // Right column: pacing toggles & numeric sliders
            this.addButton(new Button(rightX, startY, colW, 20,
                    toggleLabel("gui.theunseen.config.cinematic_sequences", this.cinematicSequences),
                    btn -> {
                        this.cinematicSequences = !this.cinematicSequences;
                        btn.setMessage(toggleLabel("gui.theunseen.config.cinematic_sequences", this.cinematicSequences));
                    }));

            this.addButton(new Button(rightX, startY + rowH, colW, 20,
                    toggleLabel("gui.theunseen.config.fast_mode", this.fastMode),
                    btn -> {
                        this.fastMode = !this.fastMode;
                        btn.setMessage(toggleLabel("gui.theunseen.config.fast_mode", this.fastMode));
                    }));

            this.addButton(new Slider(
                    rightX, startY + rowH * 2, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.event_frequency"),
                    new StringTextComponent("x"),
                    0.1D, 5.0D, this.eventFrequency,
                    true, true,
                    btn -> {},
                    slider -> this.eventFrequency = slider.getValue()
            ));

            this.addButton(new Slider(
                    rightX, startY + rowH * 3, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.nightmare_day"),
                    new StringTextComponent(""),
                    3.0D, 60.0D, this.nightmareDayInterval,
                    false, true,
                    btn -> {},
                    slider -> this.nightmareDayInterval = slider.getValueInt()
            ));

            this.addButton(new Slider(
                    rightX, startY + rowH * 4, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.max_horrors"),
                    new StringTextComponent(""),
                    1.0D, 8.0D, this.maxHorrorsPerPlayer,
                    false, true,
                    btn -> {},
                    slider -> this.maxHorrorsPerPlayer = slider.getValueInt()
            ));
        } else {
            // Page 1: Visuals, Audio & Safety
            this.addButton(new Button(leftX, startY, colW, 20,
                    toggleLabel("gui.theunseen.config.photosensitivity_safe", this.photosensitivitySafeMode),
                    btn -> {
                        this.photosensitivitySafeMode = !this.photosensitivitySafeMode;
                        btn.setMessage(toggleLabel("gui.theunseen.config.photosensitivity_safe", this.photosensitivitySafeMode));
                    }));

            this.addButton(new Button(leftX, startY + rowH, colW, 20,
                    toggleLabel("gui.theunseen.config.disable_post_shaders", this.disablePostShaders),
                    btn -> {
                        this.disablePostShaders = !this.disablePostShaders;
                        btn.setMessage(toggleLabel("gui.theunseen.config.disable_post_shaders", this.disablePostShaders));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 2, colW, 20,
                    toggleLabel("gui.theunseen.config.custom_menus", this.enableCustomMenus),
                    btn -> {
                        this.enableCustomMenus = !this.enableCustomMenus;
                        btn.setMessage(toggleLabel("gui.theunseen.config.custom_menus", this.enableCustomMenus));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 3, colW, 20,
                    toggleLabel("gui.theunseen.config.disable_flicker", this.disableMenuFlicker),
                    btn -> {
                        this.disableMenuFlicker = !this.disableMenuFlicker;
                        btn.setMessage(toggleLabel("gui.theunseen.config.disable_flicker", this.disableMenuFlicker));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 4, colW, 20,
                    toggleLabel("gui.theunseen.config.disable_camera_shake", this.disableCameraShake),
                    btn -> {
                        this.disableCameraShake = !this.disableCameraShake;
                        btn.setMessage(toggleLabel("gui.theunseen.config.disable_camera_shake", this.disableCameraShake));
                    }));

            this.addButton(new Button(leftX, startY + rowH * 5, colW, 20,
                    toggleLabel("gui.theunseen.config.disable_distortions", this.disableVisualDistortions),
                    btn -> {
                        this.disableVisualDistortions = !this.disableVisualDistortions;
                        btn.setMessage(toggleLabel("gui.theunseen.config.disable_distortions", this.disableVisualDistortions));
                    }));

            this.addButton(new Slider(
                    rightX, startY, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.jumpscare_volume"),
                    new StringTextComponent("x"),
                    0.0D, 2.0D, this.jumpscareVolume,
                    true, true,
                    btn -> {},
                    slider -> this.jumpscareVolume = slider.getValue()
            ));

            this.addButton(new Slider(
                    rightX, startY + rowH, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.ambient_volume"),
                    new StringTextComponent("x"),
                    0.0D, 2.0D, this.ambientVolume,
                    true, true,
                    btn -> {},
                    slider -> this.ambientVolume = slider.getValue()
            ));

            this.addButton(new Slider(
                    rightX, startY + rowH * 2, colW, 20,
                    new TranslationTextComponent("gui.theunseen.config.horror_intensity"),
                    new StringTextComponent("x"),
                    0.0D, 1.5D, this.horrorIntensity,
                    true, true,
                    btn -> {},
                    slider -> {
                        this.horrorIntensity = slider.getValue();
                        this.difficultyPreset = "CUSTOM";
                    }
            ));

            this.addButton(new Button(rightX, startY + rowH * 3, colW, 20,
                    toggleLabel("gui.theunseen.config.voicechat_integration", this.enableVoicechat),
                    btn -> {
                        this.enableVoicechat = !this.enableVoicechat;
                        btn.setMessage(toggleLabel("gui.theunseen.config.voicechat_integration", this.enableVoicechat));
                    }));

            this.addButton(new Button(rightX, startY + rowH * 4, colW, 20,
                    presetLabel(this.difficultyPreset),
                    btn -> {
                        cycleDifficultyPreset();
                        buildWidgets();
                    }));

            this.addButton(new Button(rightX, startY + rowH * 5, (colW - 4) / 2, 20,
                    new TranslationTextComponent("gui.theunseen.config.nf_vfx")
                            .append(new StringTextComponent(": " + this.nfVfxLevel).withStyle(TextFormatting.AQUA)),
                    btn -> {
                        this.nfVfxLevel = "FULL".equals(this.nfVfxLevel) ? "REDUCED" : ("REDUCED".equals(this.nfVfxLevel) ? "MINIMAL" : "FULL");
                        buildWidgets();
                    }));

            this.addButton(new Button(rightX + (colW - 4) / 2 + 4, startY + rowH * 5, (colW - 4) / 2, 20,
                    new TranslationTextComponent("gui.theunseen.config.nf_xhair")
                            .append(new StringTextComponent(": " + this.nfCrosshairStyle).withStyle(TextFormatting.GOLD)),
                    btn -> {
                        if ("DYNAMIC".equals(this.nfCrosshairStyle)) this.nfCrosshairStyle = "DOT";
                        else if ("DOT".equals(this.nfCrosshairStyle)) this.nfCrosshairStyle = "TACTICAL";
                        else if ("TACTICAL".equals(this.nfCrosshairStyle)) this.nfCrosshairStyle = "MINIMAL";
                        else this.nfCrosshairStyle = "DYNAMIC";
                        buildWidgets();
                    }));
        }

        // Bottom buttons: Save & Done / Reset / Cancel
        int bottomY = this.height - 32;
        int bW = Math.min(120, Math.max(88, (this.width - 28) / 3));
        int bGap = Math.min(10, Math.max(4, (this.width - bW * 3 - 12) / 2));
        int totalW = bW * 3 + bGap * 2;
        int bx = (this.width - totalW) / 2;

        this.addButton(new Button(bx, bottomY, bW, 20,
                new TranslationTextComponent("gui.theunseen.config.save"),
                btn -> saveAndClose()));

        this.addButton(new Button(bx + bW + bGap, bottomY, bW, 20,
                new TranslationTextComponent("gui.theunseen.config.reset"),
                btn -> {
                    this.jumpscareOverlays = true;
                    this.blockPauseDuringScreamer = true;
                    this.windowTitleHijack = true;
                    this.allowWorldInteractions = true;
                    this.dailyFrenzied = true;
                    this.cinematicSequences = true;
                    this.photosensitivitySafeMode = false;
                    this.disablePostShaders = false;
                    this.enableCustomMenus = true;
                    this.disableMenuFlicker = false;
                    this.enableVoicechat = false;
                    this.disableCameraShake = false;
                    this.disableVisualDistortions = false;
                    this.difficultyPreset = "NORMAL";
                    this.nfVfxLevel = "FULL";
                    this.nfCrosshairStyle = "DYNAMIC";
                    this.fastMode = false;
                    this.jumpscareVolume = 1.0D;
                    this.ambientVolume = 1.0D;
                    this.horrorIntensity = 1.0D;
                    this.eventFrequency = 1.0D;
                    this.nightmareDayInterval = 15;
                    this.maxHorrorsPerPlayer = 3;
                    buildWidgets();
                }));

        this.addButton(new Button(bx + (bW + bGap) * 2, bottomY, bW, 20,
                new TranslationTextComponent("gui.cancel"),
                btn -> onClose()));
    }

    private void cycleDifficultyPreset() {
        com.theunseen.config.HorrorDifficulty next = com.theunseen.config.HorrorDifficulty.fromConfig(this.difficultyPreset).next();
        this.difficultyPreset = next.id;
        switch (next) {
            case ATMOSPHERIC:
                this.horrorIntensity = 0.65D;
                this.eventFrequency = 0.70D;
                this.maxHorrorsPerPlayer = 2;
                this.jumpscareOverlays = false;
                break;
            case NIGHTMARE:
                this.horrorIntensity = 1.30D;
                this.eventFrequency = 1.50D;
                this.maxHorrorsPerPlayer = 5;
                this.jumpscareOverlays = true;
                break;
            case UNSEEN:
                this.horrorIntensity = 1.50D;
                this.eventFrequency = 2.00D;
                this.maxHorrorsPerPlayer = 7;
                this.jumpscareOverlays = true;
                break;
            case NORMAL:
            default:
                this.horrorIntensity = 1.00D;
                this.eventFrequency = 1.00D;
                this.maxHorrorsPerPlayer = 3;
                this.jumpscareOverlays = true;
                break;
        }
    }

    private static ITextComponent presetLabel(String preset) {
        String key = com.theunseen.config.HorrorDifficulty.fromConfig(preset).langKey;
        return new TranslationTextComponent("gui.theunseen.config.preset")
                .append(new StringTextComponent(": "))
                .append(new TranslationTextComponent(key).withStyle(TextFormatting.GOLD));
    }

    private static ITextComponent toggleLabel(String key, boolean enabled) {
        ITextComponent state = new TranslationTextComponent(
                enabled ? "gui.theunseen.config.on" : "gui.theunseen.config.off"
        ).withStyle(enabled ? TextFormatting.GREEN : TextFormatting.RED);
        return new TranslationTextComponent(key).append(new StringTextComponent(": ")).append(state);
    }

    private void saveAndClose() {
        if (ModConfig.COMMON_SPEC.isLoaded()) {
            ModConfig.ENABLE_JUMPSCARE_OVERLAYS.set(this.jumpscareOverlays);
            ModConfig.ENABLE_FULL_SCREEN_SCREAMER.set(this.jumpscareOverlays);
            ModConfig.BLOCK_PAUSE_DURING_SCREAMER.set(this.blockPauseDuringScreamer);
            ModConfig.ENABLE_WINDOW_TITLE_HIJACK.set(this.windowTitleHijack);
            ModConfig.ALLOW_WORLD_INTERACTIONS.set(this.allowWorldInteractions);
            ModConfig.ENABLE_DAILY_FRENZIED_MONSTERS.set(this.dailyFrenzied);
            ModConfig.ENABLE_CINEMATIC_SEQUENCES.set(this.cinematicSequences);
            ModConfig.PHOTOSENSITIVITY_SAFE_MODE.set(this.photosensitivitySafeMode);
            ModConfig.DISABLE_POST_SHADERS.set(this.disablePostShaders);
            ModConfig.ENABLE_CUSTOM_MENUS.set(this.enableCustomMenus);
            ModConfig.DISABLE_MENU_FLICKER.set(this.disableMenuFlicker);
            ModConfig.ENABLE_VOICECHAT_INTEGRATION.set(this.enableVoicechat);
            if (!this.enableVoicechat) com.theunseen.compat.voicechat.VoicechatCompat.disableIfNeeded();
            ModConfig.DISABLE_CAMERA_SHAKE.set(this.disableCameraShake);
            ModConfig.DISABLE_VISUAL_DISTORTIONS.set(this.disableVisualDistortions);
            ModConfig.HORROR_DIFFICULTY_PRESET.set(this.difficultyPreset);
            ModConfig.NIGHTFALL_VFX_LEVEL.set(this.nfVfxLevel);
            ModConfig.NIGHTFALL_CROSSHAIR_STYLE.set(this.nfCrosshairStyle);
            ModConfig.FAST_MODE.set(this.fastMode);
            ModConfig.JUMPSCARE_VOLUME.set(Math.max(0.0D, Math.min(2.0D, this.jumpscareVolume)));
            ModConfig.AMBIENT_VOLUME.set(Math.max(0.0D, Math.min(2.0D, this.ambientVolume)));
            ModConfig.HORROR_INTENSITY.set(Math.max(0.0D, Math.min(1.5D, this.horrorIntensity)));
            ModConfig.EVENT_FREQUENCY_MULTIPLIER.set(Math.max(0.1D, Math.min(5.0D, this.eventFrequency)));
            ModConfig.NIGHTMARE_DAY_INTERVAL.set(Math.max(3, Math.min(60, this.nightmareDayInterval)));
            ModConfig.MAX_HORRORS_PER_PLAYER.set(Math.max(1, Math.min(8, this.maxHorrorsPerPlayer)));
            ModConfig.save();
        }
        onClose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        if (ModConfig.isCustomMenusEnabled()) {
            MenuBackdropRenderer.renderSubScreenBackdrop(this.minecraft, matrixStack, this.width, this.height, mouseX, mouseY, 0.52F);
        } else {
            this.renderBackground(matrixStack);
        }
        drawCenteredString(
                matrixStack,
                this.font,
                this.cachedTitle,
                this.width / 2,
                10,
                0xFFFFFF
        );
        drawCenteredString(
                matrixStack,
                this.font,
                this.cachedSafetyWarning,
                this.width / 2,
                22,
                0xFFFF55
        );
        drawCenteredString(
                matrixStack,
                this.font,
                this.cachedStreamerHint,
                this.width / 2,
                32,
                0xAAAAAA
        );
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }
}
