package com.theunseen.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.client.ClientHorrorState;
import com.theunseen.client.gui.menu.MenuBackdropRenderer;
import com.theunseen.client.gui.menu.UnseenMenuButton;
import com.theunseen.horror.HorrorJournalData;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Horror Journal (Investigation Dossier) GUI — 5 tabs: Chronicle, Bestiary, Structures, Rituals, Endings.
 * Displays live Sanity bar, NG+ cycle, discovered lore entries, and full keyboard/mouse navigation.
 * Zero per-frame allocations inside render() — wrapped text lines are cached on tab/entry change.
 */
@OnlyIn(Dist.CLIENT)
public class HorrorJournalScreen extends Screen {

    private static final ResourceLocation JOURNAL_BG =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/horror_journal_bg.png");

    private static final int TAB_CHRONICLE = 0;
    private static final int TAB_BESTIARY = 1;
    private static final int TAB_STRUCTURES = 2;
    private static final int TAB_RITUALS = 3;
    private static final int TAB_ENDINGS = 4;

    private static final String[] ENTITY_IDS = {
            "unseen", "frenzied", "crawler", "mimic", "watcher", "horror_god",
            "faceless", "hollow", "smiling_one", "ceiling_dweller", "sleepless", "rootborn",
            "thousand_eyes", "error_entity", "weeping_mother", "colossus", "other_you", "the_nothing"
    };
    private static final String[] RITUAL_IDS = {"seal", "cleanse", "pact"};
    private static final String[] ENDING_IDS = {"banishment", "sealed", "abyssal", "beyond_endless_day"};

    @Nullable
    private final Screen parent;
    private int tab = TAB_CHRONICLE;
    private int page = 0;

    private int panelX, panelY, panelW, panelH;
    private ITextComponent cachedTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedSanityLabel = StringTextComponent.EMPTY;
    private ITextComponent cachedEntryTitle = StringTextComponent.EMPTY;
    private ITextComponent cachedPageLabel = StringTextComponent.EMPTY;
    private List<IReorderingProcessor> cachedBodyLines = null;
    private int scroll, previousSanity = -1, previousCycle = -1, previousEndings = -1;
    private long previousMask = -1, previousAdvanced = -1;

    @Override
    public void tick() {
        super.tick();
        int sanity = MathHelper.clamp(Math.round(ClientHorrorState.sanity), 0, 100);
        if (sanity != previousSanity || previousCycle != ClientHorrorState.ngPlusCycle) {
            previousSanity = sanity;
            previousCycle = ClientHorrorState.ngPlusCycle;
            cachedSanityLabel = new TranslationTextComponent("gui.theunseen.journal.sanity", sanity, previousCycle);
        }
        if (previousMask != ClientHorrorState.journalUnlockedMask || previousAdvanced != ClientHorrorState.advancedJournalMask
                || previousEndings != ClientHorrorState.endingUnlockedMask) {
            previousMask = ClientHorrorState.journalUnlockedMask;
            previousAdvanced = ClientHorrorState.advancedJournalMask;
            previousEndings = ClientHorrorState.endingUnlockedMask;
            refreshCachedEntry();
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int visible = Math.max(1, (panelH - 112) / 11);
        if (cachedBodyLines == null || cachedBodyLines.size() <= visible) return super.mouseScrolled(x, y, delta);
        scroll = MathHelper.clamp(scroll - (int)Math.signum(delta), 0, cachedBodyLines.size() - visible);
        return true;
    }
    private boolean cachedEntryUnlocked = false;
    private UnseenMenuButton prevBtn = null;
    private UnseenMenuButton nextBtn = null;

    public HorrorJournalScreen(@Nullable Screen parent) {
        super(new TranslationTextComponent("gui.theunseen.journal.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.buttons.clear();
        this.children.clear();

        this.panelW = Math.min(360, this.width - 24);
        this.panelH = Math.min(220, this.height - 24);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        this.cachedTitle = this.title.copy().withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD);
        int sanityPct = MathHelper.clamp(Math.round(ClientHorrorState.sanity), 0, 100);
        this.cachedSanityLabel = new TranslationTextComponent("gui.theunseen.journal.sanity", sanityPct, ClientHorrorState.ngPlusCycle);

        int tabCount = 5;
        int tabGap = 3;
        int tabW = (this.panelW - 16 - tabGap * (tabCount - 1)) / tabCount;
        String[] tabKeys = {
                "gui.theunseen.journal.tab.chronicle",
                "gui.theunseen.journal.tab.bestiary",
                "gui.theunseen.journal.tab.structures",
                "gui.theunseen.journal.tab.rituals",
                "gui.theunseen.journal.tab.endings"
        };
        for (int i = 0; i < tabCount; i++) {
            final int idx = i;
            this.addButton(new UnseenMenuButton(
                    this.panelX + 8 + i * (tabW + tabGap),
                    this.panelY + 28,
                    tabW, 18,
                    new TranslationTextComponent(tabKeys[i]),
                    (idx == this.tab) ? UnseenMenuButton.StyleVariant.PRIMARY : UnseenMenuButton.StyleVariant.COMPACT,
                    btn -> {
                        this.tab = idx;
                        this.page = 0;
                        this.init();
                    }
            ));
        }

        int botY = this.panelY + this.panelH - 26;
        this.prevBtn = this.addButton(new UnseenMenuButton(
                this.panelX + 10, botY, 54, 18,
                new StringTextComponent("<"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.page > 0) {
                        this.page--;
                        refreshCachedEntry();
                    }
                }
        ));
        this.nextBtn = this.addButton(new UnseenMenuButton(
                this.panelX + 68, botY, 54, 18,
                new StringTextComponent(">"),
                UnseenMenuButton.StyleVariant.COMPACT,
                btn -> {
                    if (this.page < getTabEntryCount() - 1) {
                        this.page++;
                        refreshCachedEntry();
                    }
                }
        ));
        this.addButton(new UnseenMenuButton(
                this.panelX + this.panelW - 88, botY, 78, 18,
                new TranslationTextComponent("gui.done"),
                UnseenMenuButton.StyleVariant.NORMAL,
                btn -> onClose()
        ));

        refreshCachedEntry();
    }

    private int getTabEntryCount() {
        switch (this.tab) {
            case TAB_CHRONICLE:
                return 27;
            case TAB_BESTIARY:
                return ENTITY_IDS.length;
            case TAB_STRUCTURES:
                return HorrorJournalData.STRUCTURE_IDS.length;
            case TAB_RITUALS:
                return RITUAL_IDS.length;
            case TAB_ENDINGS:
                return ENDING_IDS.length;
            default:
                return 1;
        }
    }

    private void refreshCachedEntry() {
        scroll = 0;
        int count = getTabEntryCount();
        this.page = MathHelper.clamp(this.page, 0, Math.max(0, count - 1));
        if (this.prevBtn != null) {
            this.prevBtn.active = this.page > 0;
        }
        if (this.nextBtn != null) {
            this.nextBtn.active = this.page < count - 1;
        }
        this.cachedPageLabel = new StringTextComponent((this.page + 1) + " / " + count);

        long mask = ClientHorrorState.journalUnlockedMask;
        long advMask = ClientHorrorState.advancedJournalMask;
        int bit = 0;
        boolean useAdv = false;
        ITextComponent entryTitle;
        ITextComponent entryBody;
        switch (this.tab) {
            case TAB_CHRONICLE:
                if (this.page >= 22) {
                    useAdv = true;
                    bit = 15 + this.page - 22;
                    entryTitle = new TranslationTextComponent("nightfall.record." + bit + ".title");
                    entryBody = new TranslationTextComponent("nightfall.record." + bit);
                } else if (this.page == 21) {
                    useAdv = true;
                    bit = HorrorJournalData.ADV_BIT_FALSE_AWAKENING;
                    entryTitle = new TranslationTextComponent("advancement.theunseen.survive_false_awakening.title");
                    entryBody = new TranslationTextComponent("advancement.theunseen.survive_false_awakening.description");
                } else if (this.page == 20) {
                    useAdv = true;
                    bit = HorrorJournalData.ADV_BIT_DAY_21;
                    entryTitle = new TranslationTextComponent("chronicle.theunseen.day_21.title");
                    entryBody = new TranslationTextComponent("chronicle.theunseen.day_21.omen");
                } else {
                    bit = HorrorJournalData.dayBit(this.page + 1);
                    entryTitle = new TranslationTextComponent("chronicle.theunseen.day_" + (this.page + 1) + ".title");
                    entryBody = new TranslationTextComponent("chronicle.theunseen.day_" + (this.page + 1) + ".omen");
                }
                break;
            case TAB_BESTIARY:
                if (this.page >= 6) {
                    useAdv = true;
                    bit = this.page - 6;
                } else {
                    bit = HorrorJournalData.BIT_ENTITY_UNSEEN + this.page;
                }
                entryTitle = new TranslationTextComponent("journal.theunseen.entity." + ENTITY_IDS[this.page] + ".title");
                entryBody = new TranslationTextComponent("journal.theunseen.entity." + ENTITY_IDS[this.page] + ".body");
                break;
            case TAB_STRUCTURES:
                bit = HorrorJournalData.BIT_STRUCT_LAB + this.page;
                entryTitle = new TranslationTextComponent("journal.theunseen.struct." + HorrorJournalData.STRUCTURE_IDS[this.page] + ".title");
                entryBody = new TranslationTextComponent("journal.theunseen.struct." + HorrorJournalData.STRUCTURE_IDS[this.page] + ".body");
                break;
            case TAB_RITUALS:
                bit = HorrorJournalData.BIT_RITUAL_SEAL + this.page;
                entryTitle = new TranslationTextComponent("journal.theunseen.ritual." + RITUAL_IDS[this.page] + ".title");
                entryBody = new TranslationTextComponent("journal.theunseen.ritual." + RITUAL_IDS[this.page] + ".body");
                break;
            case TAB_ENDINGS:
            default:
                if (this.page == 3) {
                    useAdv = true;
                    bit = HorrorJournalData.ADV_BIT_ENDING_NOTHING;
                } else {
                    bit = HorrorJournalData.BIT_ENDING_BANISHMENT + this.page;
                }
                entryTitle = new TranslationTextComponent("journal.theunseen.ending." + ENDING_IDS[this.page] + ".title");
                entryBody = new TranslationTextComponent("journal.theunseen.ending." + ENDING_IDS[this.page] + ".body");
                break;
        }

        // Allow rituals & day 1 to always be readable as baseline clues
        this.cachedEntryUnlocked = (this.tab == TAB_RITUALS)
                || (this.tab == TAB_CHRONICLE && this.page == 0)
                || ((useAdv ? advMask : mask) & (1L << bit)) != 0L
                || (this.tab == TAB_ENDINGS && (ClientHorrorState.endingUnlockedMask & (1 << this.page)) != 0);

        if (this.cachedEntryUnlocked) {
            this.cachedEntryTitle = entryTitle.copy().withStyle(TextFormatting.GOLD, TextFormatting.BOLD);
            this.cachedBodyLines = this.font.split(entryBody, Math.max(80, this.panelW - 36));
        } else {
            this.cachedEntryTitle = new TranslationTextComponent("gui.theunseen.journal.locked")
                    .withStyle(TextFormatting.DARK_GRAY, TextFormatting.ITALIC);
            this.cachedBodyLines = this.font.split(
                    new TranslationTextComponent("gui.theunseen.journal.locked_hint"),
                    Math.max(80, this.panelW - 36)
            );
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 262) { // Right arrow
            if (this.page < getTabEntryCount() - 1) {
                this.page++;
                refreshCachedEntry();
            }
            return true;
        } else if (keyCode == 263) { // Left arrow
            if (this.page > 0) {
                this.page--;
                refreshCachedEntry();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        MenuBackdropRenderer.drawGradientQuad(ms, 0, 0, this.width, this.height, 0xCC060308, 0xDC12040A);

        // Textured dossier parchment/obsidian panel
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 0.96F);
        this.minecraft.getTextureManager().bind(JOURNAL_BG);
        AbstractGui.blit(ms, this.panelX, this.panelY, 0.0F, 0.0F, this.panelW, this.panelH, this.panelW, this.panelH);
        RenderSystem.disableBlend();

        // Crisp crimson frame
        AbstractGui.fill(ms, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + 1, 0xAA9E1E2B);
        AbstractGui.fill(ms, this.panelX, this.panelY + this.panelH - 1, this.panelX + this.panelW, this.panelY + this.panelH, 0xAA9E1E2B);
        AbstractGui.fill(ms, this.panelX, this.panelY, this.panelX + 1, this.panelY + this.panelH, 0x809E1E2B);
        AbstractGui.fill(ms, this.panelX + this.panelW - 1, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 0x809E1E2B);

        // Title & Sanity bar
        this.font.drawShadow(ms, this.cachedTitle, this.panelX + 12, this.panelY + 10, 0xFFFFFF);
        int sw = this.font.width(this.cachedSanityLabel);
        this.font.drawShadow(ms, this.cachedSanityLabel, this.panelX + this.panelW - sw - 12, this.panelY + 10, 0xFFD4B6BE);

        // Entry content pane
        int contentY = this.panelY + 56;
        AbstractGui.fill(ms, this.panelX + 10, contentY - 4, this.panelX + this.panelW - 10, this.panelY + this.panelH - 34, 0x6A09050B);
        this.font.drawShadow(ms, this.cachedEntryTitle, this.panelX + 18, contentY + 4, 0xFFFFFF);
        AbstractGui.fill(ms, this.panelX + 18, contentY + 16, this.panelX + this.panelW - 18, contentY + 17, 0x668E1E2C);

        if (this.cachedBodyLines != null) {
            int ly = contentY + 24;
            int bodyColor = this.cachedEntryUnlocked ? 0xFFE2D8DC : 0xFF7D747B;
            for (int i = scroll; i < this.cachedBodyLines.size() && ly < this.panelY + this.panelH - 42; i++) {
                this.font.drawShadow(ms, this.cachedBodyLines.get(i), this.panelX + 18, ly, bodyColor);
                ly += 11;
            }
        }

        // Page counter
        AbstractGui.drawCenteredString(ms, this.font, this.cachedPageLabel, this.panelX + 150, this.panelY + this.panelH - 21, 0xFFB8A6AE);

        for (int i = 0; i < this.buttons.size(); i++) {
            this.buttons.get(i).render(ms, mouseX, mouseY, partialTicks);
        }
    }
}
