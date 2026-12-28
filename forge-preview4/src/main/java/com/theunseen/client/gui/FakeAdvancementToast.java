package com.theunseen.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.theunseen.TheUnseenMod;
import com.theunseen.config.ModConfig;
import com.theunseen.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.toasts.IToast;
import net.minecraft.client.gui.toasts.ToastGui;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Искажённое фейковое достижение с кастомной рамкой corrupted_toast.png (160x32)
 * и лёгкой дрожью текста на второй половине показа (учитывает photosensitivitySafeMode).
 */
@OnlyIn(Dist.CLIENT)
public class FakeAdvancementToast implements IToast {

    private static final long DISPLAY_DURATION_MS = 5000L;
    private static final ResourceLocation CORRUPTED_TOAST_TEX =
            new ResourceLocation(TheUnseenMod.MOD_ID, "textures/gui/corrupted_toast.png");

    private final ITextComponent title;
    private final ITextComponent description;
    private final ItemStack iconStack;

    public FakeAdvancementToast(ITextComponent title, ITextComponent description) {
        this.title = (title != null) ? title : StringTextComponent.EMPTY;
        this.description = (description != null) ? description : StringTextComponent.EMPTY;
        ItemStack stack = ItemStack.EMPTY;
        if (ModItems.EYE_OF_HORROR_GOD.isPresent()) {
            stack = new ItemStack(ModItems.EYE_OF_HORROR_GOD.get());
        }
        if (stack.isEmpty()) {
            stack = new ItemStack(Items.ENDER_EYE);
        }
        this.iconStack = stack;
    }

    @Override
    public Visibility render(MatrixStack matrixStack, ToastGui toastGui, long deltaMs) {
        if (toastGui == null) {
            return Visibility.HIDE;
        }
        Minecraft mc = toastGui.getMinecraft();
        if (mc == null || mc.player == null || mc.level == null) {
            return Visibility.HIDE;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bind(CORRUPTED_TOAST_TEX);
        AbstractGui.blit(matrixStack, 0, 0, 0.0F, 0.0F, this.width(), this.height(), 160, 32);

        float jitterX = 0.0F;
        float jitterY = 0.0F;
        if (deltaMs > 2600L && !ModConfig.isPhotosensitivitySafeMode()) {
            double t = deltaMs * 0.065D;
            jitterX = (float) (Math.sin(t * 2.1D) * 0.9D);
            jitterY = (float) (Math.cos(t * 2.7D) * 0.7D);
        }

        mc.font.draw(matrixStack, this.title, 30.0F + jitterX, 7.0F + jitterY, 0xFFFF2A2A);
        mc.font.draw(matrixStack, this.description, 30.0F - jitterX * 0.6F, 18.0F, 0xFFEAEAEA);

        if (!this.iconStack.isEmpty()) {
            mc.getItemRenderer().renderAndDecorateFakeItem(this.iconStack, 8, 8);
        }

        RenderSystem.disableBlend();
        return deltaMs >= DISPLAY_DURATION_MS ? Visibility.HIDE : Visibility.SHOW;
    }
}
