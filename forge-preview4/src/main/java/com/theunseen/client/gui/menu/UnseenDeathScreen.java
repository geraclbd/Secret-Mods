package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.config.ModConfig;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.DirtMessageScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.realms.RealmsBridgeScreen;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Dramatic horror Death Screen featuring crimson fade-in, drifting blood-ash particles,
 * full Hardcore mode parity, Day X / 20 & score metadata, rotating epitaphs,
 * multiplayer/Realms/singleplayer safe disconnect, and the vanilla 20-tick button lock.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenDeathScreen extends DeathScreen {

    private static final String[] EPITAPH_KEYS = {
            "gui.theunseen.death.epitaph.1",
            "gui.theunseen.death.epitaph.2",
            "gui.theunseen.death.epitaph.3",
            "gui.theunseen.death.epitaph.4",
            "gui.theunseen.death.epitaph.5",
            "gui.theunseen.death.epitaph.6"
    };
    private static final int ASH_COUNT = 28;
    private static final Random RNG = new Random();

    @Nullable
    private final ITextComponent causeText;
    private final boolean isHardcore;
    private int delayTicks = 0;
    private long openedMs = 0L;

    private final float[] ashX = new float[ASH_COUNT];
    private final float[] ashY = new float[ASH_COUNT];
    private final float[] ashV = new float[ASH_COUNT];
    private long lastDrawMs = 0L;

    private ITextComponent cachedTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedMeta = StringTextComponent.EMPTY;
    private ITextComponent cachedEpitaph = StringTextComponent.EMPTY;
    private ITextComponent cachedHardcoreNote = StringTextComponent.EMPTY;
    private UnseenMenuButton respawnBtn = null;
    private UnseenMenuButton titleBtn = null;
    private int titleDrawY = 24;
    private int causeTextY = 58;
    private int metaDrawY = 72;
    private int epitaphDrawY = 86;

    public UnseenDeathScreen(@Nullable ITextComponent causeOfDeath, boolean hardcore) {
        super(causeOfDeath, hardcore);
        this.causeText = causeOfDeath;
        this.isHardcore = hardcore;
        for (int i = 0; i < ASH_COUNT; i++) {
            this.ashX[i] = RNG.nextFloat();
            this.ashY[i] = RNG.nextFloat();
            this.ashV[i] = 0.03F + RNG.nextFloat() * 0.06F;
        }
    }

    @Override
    protected void init() {
        // NOTE: Do NOT call super.init() — full custom horror layout.
        this.buttons.clear();
        this.children.clear();
        boolean firstInit = (this.openedMs == 0L);
        if (firstInit) {
            this.openedMs = System.currentTimeMillis();
            this.delayTicks = 0;
            this.cachedEpitaph = new TranslationTextComponent(
                    this.isHardcore ? "gui.theunseen.death.hardcore_epitaph" : EPITAPH_KEYS[RNG.nextInt(EPITAPH_KEYS.length)]
            ).withStyle(TextFormatting.ITALIC);
        }

        this.cachedTitle = new TranslationTextComponent(this.isHardcore ? "deathScreen.title.hardcore" : "gui.theunseen.death.title")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
        this.cachedHardcoreNote = new TranslationTextComponent("gui.theunseen.death.hardcore_badge")
                .withStyle(TextFormatting.GOLD);

        int day = Math.min(20, Math.max(1, ClientHorrorState.currentDay));
        int score = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.getScore() : 0;
        this.cachedMeta = new TranslationTextComponent("gui.theunseen.death.meta", day, score);

        int btnW = Math.min(212, Math.max(166, this.width - 40));
        int cx = this.width / 2;
        int x0 = cx - btnW / 2;
        int y = Math.min(this.height - 62, Math.max(114, this.height / 2 + 18));
        this.titleDrawY = Math.max(14, Math.min(y - 84, this.height / 2 - 74));
        this.causeTextY = this.titleDrawY + 32;
        this.metaDrawY = this.titleDrawY + 46;
        this.epitaphDrawY = this.titleDrawY + 60;

        this.respawnBtn = this.addButton(new UnseenMenuButton(
                x0, y, btnW, 22,
                new TranslationTextComponent(this.isHardcore ? "deathScreen.spectate" : "deathScreen.respawn"),
                UnseenMenuButton.StyleVariant.PRIMARY,
                btn -> {
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.respawn();
                        this.minecraft.setScreen(null);
                    }
                }
        ));
        this.titleBtn = this.addButton(new UnseenMenuButton(
                x0, y + 28, btnW, 20,
                new TranslationTextComponent("deathScreen.titleScreen"),
                UnseenMenuButton.StyleVariant.DANGER,
                btn -> confirmExitToTitle()
        ));

        boolean unlocked = (this.delayTicks >= 20);
        this.respawnBtn.active = unlocked;
        boolean allowTitle = this.isHardcore || (this.minecraft != null && this.minecraft.getUser() != null);
        this.titleBtn.active = unlocked && allowTitle;
    }

    private void confirmExitToTitle() {
        if (this.minecraft == null) {
            return;
        }
        if (this.isHardcore) {
            exitToTitleScreen();
            return;
        }
        ConfirmScreen confirm = new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        exitToTitleScreen();
                    } else if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.respawn();
                        this.minecraft.setScreen(null);
                    }
                },
                new TranslationTextComponent("deathScreen.quit.confirm"),
                StringTextComponent.EMPTY,
                new TranslationTextComponent("deathScreen.titleScreen"),
                new TranslationTextComponent("deathScreen.respawn")
        );
        this.minecraft.setScreen(confirm);
    }

    private void exitToTitleScreen() {
        if (this.minecraft == null) {
            return;
        }
        boolean local = this.minecraft.isLocalServer();
        boolean realms = this.minecraft.isConnectedToRealms();
        if (this.minecraft.level != null) {
            this.minecraft.level.disconnect();
        }
        if (local) {
            this.minecraft.clearLevel(new DirtMessageScreen(new TranslationTextComponent("menu.savingLevel")));
        } else {
            this.minecraft.clearLevel();
        }
        Screen menu = ModConfig.isCustomMenusEnabled() ? new UnseenMainMenuScreen() : new MainMenuScreen();
        if (local) {
            this.minecraft.setScreen(menu);
        } else if (realms) {
            RealmsBridgeScreen bridge = new RealmsBridgeScreen();
            bridge.switchToRealms(menu);
        } else {
            this.minecraft.setScreen(new MultiplayerScreen(menu));
        }
    }

    @Override
    public void tick() {
        if (this.delayTicks < 20) {
            this.delayTicks++;
        }
        if (this.delayTicks >= 20) {
            if (this.respawnBtn != null) {
                this.respawnBtn.active = true;
            }
            if (this.titleBtn != null) {
                boolean allowTitle = this.isHardcore || (this.minecraft != null && this.minecraft.getUser() != null);
                this.titleBtn.active = allowTitle;
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.causeText != null && mouseY >= this.causeTextY - 2 && mouseY <= this.causeTextY + 10) {
            Style style = this.getClickedDeathCauseStyle((int) mouseX);
            if (style != null && style.getClickEvent() != null && style.getClickEvent().getAction() == ClickEvent.Action.OPEN_URL) {
                this.handleComponentClicked(style);
                return false;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Nullable
    private Style getClickedDeathCauseStyle(int mouseX) {
        if (this.causeText == null) {
            return null;
        }
        int textW = this.font.width(this.causeText);
        int left = this.width / 2 - textW / 2;
        int right = this.width / 2 + textW / 2;
        if (mouseX >= left && mouseX <= right) {
            return this.font.getSplitter().componentStyleAtWidth(this.causeText, mouseX - left);
        }
        return null;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        long now = System.currentTimeMillis();
        float dt = (lastDrawMs == 0L) ? 0.016F : MathHelper.clamp((now - lastDrawMs) / 1000.0F, 0.001F, 0.1F);
        lastDrawMs = now;
        float fade = MathHelper.clamp((now - this.openedMs) / 900.0F, 0.0F, 1.0F);

        int topCol = MenuBackdropRenderer.applyAlpha(this.isHardcore ? 0xE6340208 : 0xD82A040A, fade);
        int botCol = MenuBackdropRenderer.applyAlpha(0xEE080204, fade);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        MenuBackdropRenderer.drawGradientQuad(ms, 0, 0, this.width, this.height, topCol, botCol);

        // Drifting blood-ash particles
        for (int i = 0; i < ASH_COUNT; i++) {
            this.ashY[i] -= this.ashV[i] * dt;
            if (this.ashY[i] < -0.04F) {
                this.ashY[i] = 1.04F;
                this.ashX[i] = RNG.nextFloat();
            }
            int px = (int) (this.ashX[i] * this.width);
            int py = (int) (this.ashY[i] * this.height);
            int a = MathHelper.clamp(Math.round(fade * 145.0F), 0, 180);
            AbstractGui.fill(ms, px, py, px + 2, py + 2, (a << 24) | 0xD42A36);
        }
        RenderSystem.disableBlend();

        int cx = this.width / 2;
        int titleY = this.titleDrawY;

        if (this.isHardcore && titleY >= 12) {
            AbstractGui.drawCenteredString(ms, this.font, this.cachedHardcoreNote, cx, Math.max(4, titleY - 10), 0xFFFFCC44);
        }

        ms.pushPose();
        try {
            ms.translate(cx, titleY, 0.0F);
            float tScale = (this.font.width(this.cachedTitle) * 2 > this.width - 24) ? 1.5F : 2.0F;
            ms.scale(tScale, tScale, 1.0F);
            AbstractGui.drawCenteredString(ms, this.font, this.cachedTitle, 0, 0, 0xFFFFFF);
        } finally {
            ms.popPose();
        }

        // Hairline crimson rule below title
        int lineW = Math.min(180, this.width - 60);
        AbstractGui.fill(ms, cx - lineW / 2, titleY + 24, cx + lineW / 2, titleY + 25, 0xAA9E1E2B);

        if (this.causeText != null) {
            AbstractGui.drawCenteredString(ms, this.font, this.causeText, cx, this.causeTextY, 0xFFE6D4D6);
        }
        AbstractGui.drawCenteredString(ms, this.font, this.cachedMeta, cx, this.metaDrawY, 0xFFB8969E);
        if (this.epitaphDrawY + 12 < this.height - 62) {
            AbstractGui.drawCenteredString(ms, this.font, this.cachedEpitaph, cx, this.epitaphDrawY, 0xA8968088);
        }

        for (int i = 0; i < this.buttons.size(); i++) {
            this.buttons.get(i).render(ms, mouseX, mouseY, partialTicks);
        }

        if (this.causeText != null && mouseY >= this.causeTextY - 2 && mouseY <= this.causeTextY + 10) {
            Style hoveredStyle = this.getClickedDeathCauseStyle(mouseX);
            if (hoveredStyle != null && hoveredStyle.getHoverEvent() != null) {
                this.renderComponentHoverEffect(ms, hoveredStyle, mouseX, mouseY);
            }
        }
    }
}
