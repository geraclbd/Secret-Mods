package com.theunseen.client.gui.menu;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.client.gui.HorrorJournalScreen;
import com.theunseen.client.gui.UnseenConfigScreen;
import com.theunseen.config.ModConfig;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screen.ConfirmOpenLinkScreen;
import net.minecraft.client.gui.screen.DirtMessageScreen;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ShareToLanScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.realms.RealmsBridgeScreen;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.client.gui.screen.ModListScreen;

/**
 * Redesigned Pause Menu displaying current Day X / 20 and Horror Phase badge
 * while preserving every vanilla & Forge action cleanly.
 */
@OnlyIn(Dist.CLIENT)
public class UnseenPauseScreen extends IngameMenuScreen {

    private final boolean showPause;
    private ITextComponent cachedTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedDayBadge = StringTextComponent.EMPTY;
    private int panelX0, panelY0, panelX1, panelY1;

    public UnseenPauseScreen(boolean showPauseMenu) {
        super(showPauseMenu);
        this.showPause = showPauseMenu;
    }

    @Override
    protected void init() {
        // NOTE: Do NOT call super.init() — full custom layout.
        this.buttons.clear();
        this.children.clear();

        this.cachedTitle = new TranslationTextComponent(this.showPause ? "gui.theunseen.pause.title" : "menu.game")
                .withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);

        int day = Math.max(1, ClientHorrorState.currentDay);
        String phaseKey;
        if (ClientHorrorState.curseCleared) {
            phaseKey = "gui.theunseen.pause.phase.cleared";
        } else if (ClientHorrorState.inNightmareRealm || ClientHorrorState.parkourActive) {
            phaseKey = "gui.theunseen.pause.phase.void";
        } else if (day >= 20) {
            phaseKey = "gui.theunseen.pause.phase.day20";
        } else if (day >= 15) {
            phaseKey = "gui.theunseen.pause.phase.nightmare";
        } else if (day >= 10) {
            phaseKey = "gui.theunseen.pause.phase.blood_moon";
        } else {
            phaseKey = "gui.theunseen.pause.phase.watching";
        }
        this.cachedDayBadge = new TranslationTextComponent("gui.theunseen.pause.day_badge", Math.min(20, day))
                .append(new StringTextComponent(" • "))
                .append(new TranslationTextComponent(phaseKey));

        int w = Math.min(248, Math.max(176, this.width - 36));
        int halfW = (w - 6) / 2;
        int btnH = 20;
        int gap = 5;
        int totalH = this.showPause ? (btnH * 5 + gap * 4 + 44) : (btnH + 28);
        int cx = this.width / 2;
        int x0 = cx - w / 2;
        int y = Math.max(40, (this.height - totalH) / 2 + 24);

        this.panelX0 = x0 - 12;
        this.panelY0 = y - 36;
        this.panelX1 = x0 + w + 12;
        this.panelY1 = y + (this.showPause ? (btnH * 5 + gap * 4) : btnH) + 12;

        this.addButton(new UnseenMenuButton(
                x0, y, w, btnH,
                new TranslationTextComponent("menu.returnToGame"),
                UnseenMenuButton.StyleVariant.PRIMARY,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(null);
                        this.minecraft.mouseHandler.grabMouse();
                    }
                }
        ));

        if (!this.showPause) {
            return;
        }

        y += btnH + gap;
        this.addButton(new UnseenMenuButton(
                x0, y, halfW, btnH,
                new TranslationTextComponent("gui.advancements"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.setScreen(new AdvancementsScreen(this.minecraft.player.connection.getAdvancements()));
                    }
                }
        ));
        this.addButton(new UnseenMenuButton(
                x0 + halfW + 6, y, w - halfW - 6, btnH,
                new TranslationTextComponent("gui.stats"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.setScreen(new StatsScreen(this, this.minecraft.player.getStats()));
                    }
                }
        ));

        y += btnH + gap;
        this.addButton(new UnseenMenuButton(
                x0, y, halfW, btnH,
                new TranslationTextComponent("menu.options"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
                    }
                }
        ));
        this.addButton(new UnseenMenuButton(
                x0 + halfW + 6, y, w - halfW - 6, btnH,
                new TranslationTextComponent("gui.theunseen.menu.horror_config"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new UnseenConfigScreen(this));
                    }
                }
        ));

        y += btnH + gap;
        this.addButton(new UnseenMenuButton(
                x0, y, halfW, btnH,
                new TranslationTextComponent("gui.theunseen.journal.short"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new HorrorJournalScreen(this));
                    }
                }
        ));
        boolean canLan = this.minecraft != null
                && this.minecraft.hasSingleplayerServer()
                && this.minecraft.getSingleplayerServer() != null
                && !this.minecraft.getSingleplayerServer().isPublished();
        UnseenMenuButton lanBtn = this.addButton(new UnseenMenuButton(
                x0 + halfW + 6, y, w - halfW - 6, btnH,
                new TranslationTextComponent("menu.shareToLan"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new ShareToLanScreen(this));
                    }
                }
        ));
        lanBtn.active = canLan;

        y += btnH + gap;
        boolean localServer = this.minecraft != null && this.minecraft.isLocalServer();
        this.addButton(new UnseenMenuButton(
                x0, y, w, btnH,
                new TranslationTextComponent(localServer ? "menu.returnToMenu" : "menu.disconnect"),
                UnseenMenuButton.StyleVariant.DANGER,
                btn -> disconnectAndReturn()
        ));

        if (this.height >= 220) {
            y += btnH + gap;
            int thirdW = (w - 8) / 3;
            String feedbackUrl = SharedConstants.getCurrentVersion().isStable()
                    ? "https://aka.ms/javafeedback?ref=game"
                    : "https://aka.ms/snapshotfeedback?ref=game";
            this.addButton(new UnseenMenuButton(
                    x0, y, thirdW, 18,
                    new TranslationTextComponent("gui.theunseen.menu.mods"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> {
                        if (this.minecraft != null) {
                            this.minecraft.setScreen(new ModListScreen(this));
                        }
                    }
            ));
            this.addButton(new UnseenMenuButton(
                    x0 + thirdW + 4, y, thirdW, 18,
                    new TranslationTextComponent("menu.sendFeedback"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> openExternalUrl(feedbackUrl)
            ));
            this.addButton(new UnseenMenuButton(
                    x0 + (thirdW + 4) * 2, y, w - (thirdW + 4) * 2, 18,
                    new TranslationTextComponent("menu.reportBugs"),
                    UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> openExternalUrl("https://aka.ms/snapshotbugs?ref=game")
            ));
            this.panelY1 = y + 26;
        }
    }

    private void disconnectAndReturn() {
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

    private void openExternalUrl(String url) {
        if (this.minecraft == null) {
            return;
        }
        this.minecraft.setScreen(new ConfirmOpenLinkScreen(confirmed -> {
            if (confirmed) {
                Util.getPlatform().openUri(url);
            }
            this.minecraft.setScreen(this);
        }, url, true));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        // Dark translucent obsidian overlay over frozen live world
        MenuBackdropRenderer.drawGradientQuad(ms, 0, 0, this.width, this.height, 0xCC060308, 0xDC11050A);

        if (this.showPause) {
            // Obsidian framed panel
            AbstractGui.fill(ms, this.panelX0, this.panelY0, this.panelX1, this.panelY1, 0xB80A060B);
            AbstractGui.fill(ms, this.panelX0, this.panelY0, this.panelX1, this.panelY0 + 1, 0xB08E1E2C);
            AbstractGui.fill(ms, this.panelX0, this.panelY1 - 1, this.panelX1, this.panelY1, 0x808E1E2C);
            AbstractGui.fill(ms, this.panelX0, this.panelY0, this.panelX0 + 1, this.panelY1, 0x608E1E2C);
            AbstractGui.fill(ms, this.panelX1 - 1, this.panelY0, this.panelX1, this.panelY1, 0x608E1E2C);

            AbstractGui.drawCenteredString(ms, this.font, this.cachedTitle, this.width / 2, this.panelY0 + 10, 0xFFFFFF);
            AbstractGui.drawCenteredString(ms, this.font, this.cachedDayBadge, this.width / 2, this.panelY0 + 22, 0xFFD4B8BE);
        } else {
            AbstractGui.drawCenteredString(ms, this.font, this.cachedTitle, this.width / 2, 16, 0xFFFFFF);
        }

        for (int i = 0; i < this.buttons.size(); i++) {
            this.buttons.get(i).render(ms, mouseX, mouseY, partialTicks);
        }
    }
}
