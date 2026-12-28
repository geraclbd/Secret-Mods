package com.theunseen.nightfall.weapon;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class NightfallAttachmentItem extends Item {

    public final NightfallAttachment attachment;

    public NightfallAttachmentItem(NightfallAttachment attachment, Item.Properties properties) {
        super(properties);
        this.attachment = attachment;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.attach." + this.attachment.id).withStyle(TextFormatting.AQUA));
    }
}
