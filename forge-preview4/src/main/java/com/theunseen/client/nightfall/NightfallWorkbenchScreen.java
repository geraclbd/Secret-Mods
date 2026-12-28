package com.theunseen.client.nightfall;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.theunseen.network.ModNetworking;
import com.theunseen.network.packet.NightfallWeaponActionPacket;
import com.theunseen.nightfall.weapon.NightfallAttachment;
import com.theunseen.nightfall.weapon.NightfallWeaponItem;
import com.theunseen.nightfall.weapon.NightfallWeaponSpec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Interactive NIGHTFALL Tactical Workbench screen featuring live 3D weapon preview,
 * real-time stat recalculation, 4 attachment slot selectors, and field repair.
 */
@OnlyIn(Dist.CLIENT)
public class NightfallWorkbenchScreen extends Screen {

    private float previewYaw = 0.0F;

    public NightfallWorkbenchScreen() {
        super(new TranslationTextComponent("gui.theunseen.nightfall_workbench"));
    }

    @Override
    protected void init() {
        int panelX = Math.max(8, (this.width - 300) / 2);
        int panelY = Math.max(8, (this.height - 196) / 2);

        // 4 attachment slot buttons (right side)
        int bx = panelX + 162;
        int by = panelY + 26;
        int slotIdx = 0;
        for (NightfallAttachment.Slot s : NightfallAttachment.Slot.values()) {
            final NightfallAttachment.Slot slot = s;
            this.addButton(new Button(bx, by + slotIdx * 28, 126, 20,
                    new TranslationTextComponent("gui.theunseen.nf_slot." + s.name().toLowerCase()),
                    btn -> cycleSlotAttachment(slot)));
            slotIdx++;
        }

        // Repair & Close buttons
        this.addButton(new Button(panelX + 12, panelY + 162, 136, 20,
                new TranslationTextComponent("gui.theunseen.nf_repair"),
                btn -> ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_REPAIR_WORKBENCH, ""))));
        this.addButton(new Button(panelX + 162, panelY + 162, 126, 20,
                new TranslationTextComponent("gui.done"),
                btn -> this.onClose()));
    }

    private void cycleSlotAttachment(NightfallAttachment.Slot slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof NightfallWeaponItem)) {
            return;
        }
        NightfallAttachment current = NightfallWeaponItem.getAttachment(held, slot);
        NightfallAttachment[] all = NightfallAttachment.values();
        int startIdx = -1;
        if (current != null) {
            for (int i = 0; i < all.length; i++) {
                if (all[i] == current) {
                    startIdx = i;
                    break;
                }
            }
        }
        for (int offset = 1; offset <= all.length; offset++) {
            NightfallAttachment a = all[(startIdx + offset) % all.length];
            if (a.slot != slot || a == current) {
                continue;
            }
            if (mc.player.isCreative() || playerOwnsAttachment(mc.player, a)) {
                ModNetworking.sendToServer(new NightfallWeaponActionPacket(NightfallWeaponActionPacket.ACTION_SET_ATTACHMENT, a.id));
                return;
            }
        }
    }

    private static boolean playerOwnsAttachment(net.minecraft.entity.player.PlayerEntity player, NightfallAttachment att) {
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            ItemStack s = player.inventory.getItem(i);
            if (!s.isEmpty() && s.getItem() instanceof com.theunseen.nightfall.weapon.NightfallAttachmentItem
                    && ((com.theunseen.nightfall.weapon.NightfallAttachmentItem) s.getItem()).attachment == att) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        this.previewYaw += 0.9F;

        int panelW = Math.min(300, this.width - 12);
        int panelH = Math.min(196, this.height - 12);
        int panelX = (this.width - panelW) / 2;
        int panelY = (this.height - panelH) / 2;

        AbstractGui.fill(ms, panelX, panelY, panelX + panelW, panelY + panelH, 0xEE0F151D);
        AbstractGui.fill(ms, panelX, panelY, panelX + panelW, panelY + 2, 0xFF39A8D8);
        AbstractGui.drawCenteredString(ms, this.font, this.title, this.width / 2, panelY + 8, 0xFFEAF6FF);

        Minecraft mc = Minecraft.getInstance();
        ItemStack held = (mc.player != null) ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        if (!held.isEmpty() && held.getItem() instanceof NightfallWeaponItem) {
            NightfallWeaponSpec spec = ((NightfallWeaponItem) held.getItem()).spec;

            // Live 3D rotating articulated weapon preview with attachments (positive Z scale + depth clear!)
            com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
            com.mojang.blaze3d.systems.RenderSystem.setupGui3DDiffuseLighting(
                    new net.minecraft.util.math.vector.Vector3f(-0.2F, 1.0F, -0.7F),
                    new net.minecraft.util.math.vector.Vector3f(0.2F, 1.0F, 0.7F));
            ms.pushPose();
            ms.translate(panelX + 82.0F, panelY + 66.0F, 260.0F);
            ms.scale(124.0F, -124.0F, -124.0F);
            IRenderTypeBuffer.Impl buf = mc.renderBuffers().bufferSource();
            float oscYaw = (float) Math.sin(this.previewYaw * 0.025F) * 28.0F;
            NightfallWeaponISTER.renderWorkbenchPreview(held, oscYaw, ms, buf,
                    0x00F000F0, OverlayTexture.NO_OVERLAY);
            buf.endBatch();
            ms.popPose();
            com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();

            // Live stat readout
            float dmg = spec.damage;
            float spread = spec.spreadDeg;
            float noise = spec.noiseRadius;
            for (NightfallAttachment.Slot s : NightfallAttachment.Slot.values()) {
                NightfallAttachment a = NightfallWeaponItem.getAttachment(held, s);
                if (a != null) {
                    dmg *= (1.0F + a.damageBonus);
                    spread *= Math.max(0.25F, 1.0F + a.spreadDelta);
                    noise *= Math.max(0.30F, 1.0F + a.noiseDelta);
                }
            }
            int sy = panelY + 108;
            this.font.drawShadow(ms, I18n.get("item.theunseen." + spec.id), panelX + 14, sy, 0xFF7CEEFF);
            this.font.drawShadow(ms, "DMG: " + String.format("%.1f", dmg) + (spec.pellets > 1 ? "x" + spec.pellets : ""), panelX + 14, sy + 12, 0xFFE6EDF3);
            this.font.drawShadow(ms, "SPR: " + String.format("%.2f", spread) + "  NOISE: " + Math.round(noise), panelX + 14, sy + 24, 0xFFB6C6D6);
            this.font.drawShadow(ms, "MAG: " + NightfallWeaponItem.getAmmo(held) + "/" + NightfallWeaponItem.getEffectiveMagCapacity(held, spec), panelX + 14, sy + 36, 0xFFFFBE3B);
        } else {
            AbstractGui.drawCenteredString(ms, this.font,
                    new TranslationTextComponent("gui.theunseen.nf_hold_weapon"),
                    panelX + 80, panelY + 76, 0xFF9FB3C8);
        }

        super.render(ms, mouseX, mouseY, partialTicks);

        // Show currently installed attachment label beneath each slot button
        if (!held.isEmpty() && held.getItem() instanceof NightfallWeaponItem) {
            int bx = Math.max(8, (this.width - 300) / 2) + 162;
            int by = Math.max(8, (this.height - 196) / 2) + 26;
            int slotIdx = 0;
            for (NightfallAttachment.Slot s : NightfallAttachment.Slot.values()) {
                NightfallAttachment cur = NightfallWeaponItem.getAttachment(held, s);
                String label = (cur != null) ? I18n.get("item.theunseen." + cur.itemId) : "—";
                this.font.drawShadow(ms, label, bx + 4, by + slotIdx * 28 + 20, cur != null ? 0xFF7CEEFF : 0xFF6B7C8D);
                slotIdx++;
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
