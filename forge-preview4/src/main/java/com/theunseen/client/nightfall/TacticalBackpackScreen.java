package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.nightfall.gadget.TacticalBackpackContainer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Clean dark tactical UI for the 27-slot Tactical Backpack (zero extra texture asset failures).
 */
@OnlyIn(Dist.CLIENT)
public class TacticalBackpackScreen extends ContainerScreen<TacticalBackpackContainer> {

    public TacticalBackpackScreen(TacticalBackpackContainer container, PlayerInventory inv, ITextComponent title) {
        super(container, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        super.render(ms, mouseX, mouseY, partialTicks);
        this.renderTooltip(ms, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        AbstractGui.fill(ms, x, y, x + this.imageWidth, y + this.imageHeight, 0xEE14181E);
        AbstractGui.fill(ms, x, y, x + this.imageWidth, y + 1, 0xFF3A4A5C);
        AbstractGui.fill(ms, x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF3A4A5C);
        AbstractGui.fill(ms, x, y, x + 1, y + this.imageHeight, 0xFF3A4A5C);
        AbstractGui.fill(ms, x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF3A4A5C);

        // Draw 3x9 backpack slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(ms, x + 7 + col * 18, y + 17 + row * 18);
            }
        }
        // Draw player inventory 3x9 + hotbar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(ms, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(ms, x + 7 + col * 18, y + 141);
        }
    }

    private static void drawSlot(MatrixStack ms, int sx, int sy) {
        AbstractGui.fill(ms, sx, sy, sx + 18, sy + 18, 0xFF232933);
        AbstractGui.fill(ms, sx + 1, sy + 1, sx + 17, sy + 17, 0xFF0E1116);
    }
}
