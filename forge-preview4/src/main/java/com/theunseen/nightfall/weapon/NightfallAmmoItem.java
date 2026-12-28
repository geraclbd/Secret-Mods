package com.theunseen.nightfall.weapon;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class NightfallAmmoItem extends Item {

    public final NightfallAmmoType ammoType;

    public NightfallAmmoItem(NightfallAmmoType ammoType, Item.Properties properties) {
        super(properties);
        this.ammoType = ammoType;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.theunseen.ammo." + this.ammoType.id).withStyle(this.ammoType.color));
    }
}
